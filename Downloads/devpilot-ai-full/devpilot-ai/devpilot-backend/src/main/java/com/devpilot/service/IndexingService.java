package com.devpilot.service;

import com.devpilot.analysis.*;
import com.devpilot.dto.IndexingJobResponse;
import com.devpilot.entity.*;
import com.devpilot.exception.ResourceNotFoundException;
import com.devpilot.integration.GitHubClient;
import com.devpilot.mapper.ApiMapper;
import com.devpilot.repository.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.*;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

/** Synchronous full re-index. The download runs outside any database transaction. */
@Service
public class IndexingService {
    private final ProjectRepositoryJpaRepository repositories;
    private final IndexingJobRepository jobs;
    private final RepositoryFileRepository files;
    private final CodeSymbolRepository symbols;
    private final CodeChunkRepository chunks;
    private final DependencyRepository dependencies;
    private final GitHubClient github;
    private final TransactionTemplate tx;
    private final JdbcTemplate jdbc;

    public IndexingService(ProjectRepositoryJpaRepository repositories, IndexingJobRepository jobs,
            RepositoryFileRepository files, CodeSymbolRepository symbols, CodeChunkRepository chunks,
            DependencyRepository dependencies, GitHubClient github, TransactionTemplate tx, JdbcTemplate jdbc) {
        this.repositories = repositories;
        this.jobs = jobs;
        this.files = files;
        this.symbols = symbols;
        this.chunks = chunks;
        this.dependencies = dependencies;
        this.github = github;
        this.tx = tx;
        this.jdbc = jdbc;
    }

    public IndexingJobResponse index(UUID repositoryId) {
        ProjectRepository repo = repositories.findById(repositoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Repository", repositoryId));
        IndexingJob job = new IndexingJob(repo, IndexingStatus.RUNNING);
        job.setStartedAt(Instant.now());
        IndexingJob running = jobs.saveAndFlush(job); // the partial unique index rejects a second run
        try {
            var download = github.download(repo.getRepositoryUrl(), repo.getDefaultBranch());
            var analysis = JavaAnalyzer.analyze(download.files());
            return tx.execute(status -> {
                store(repositoryId, download.files(), analysis);
                repositories.findById(repositoryId).orElseThrow().setLatestIndexedCommit(download.commit());
                running.setStatus(IndexingStatus.COMPLETED);
                running.setCompletedAt(Instant.now());
                running.setTotalFiles(download.files().size() + download.skipped());
                running.setFilesProcessed(download.files().size());
                return ApiMapper.toResponse(jobs.save(running));
            });
        } catch (RuntimeException e) {
            jdbc.update("UPDATE indexing_jobs SET status = 'FAILED', completed_at = now(), error_message = ? "
                    + "WHERE id = ?", e.getMessage(), running.getId());
            throw e;
        }
    }

    private void store(UUID repositoryId, List<SourceFile> sources, JavaAnalyzer.Analysis analysis) {
        jdbc.update("DELETE FROM repository_files WHERE repository_id = ?", repositoryId); // children cascade
        ProjectRepository repo = repositories.getReferenceById(repositoryId);
        Map<String, RepositoryFile> byPath = new HashMap<>();
        for (SourceFile source : sources) {
            String path = source.path();
            String name = path.substring(path.lastIndexOf('/') + 1);
            if (path.length() > 2000 || name.length() > 255) continue;
            RepositoryFile file = new RepositoryFile(repo, path, name, sha256(source.content()),
                    source.content().getBytes(StandardCharsets.UTF_8).length);
            file.setExtension("java");
            file.setLanguage("Java");
            file.setLastIndexedAt(Instant.now());
            byPath.put(path, files.save(file));
        }
        Map<String, CodeSymbol> types = new HashMap<>();
        for (var s : analysis.symbols()) {
            RepositoryFile file = byPath.get(s.path());
            if (file == null) continue;
            CodeSymbol symbol = new CodeSymbol(file, s.name(), SymbolType.valueOf(s.kind()), s.qualifiedName(),
                    s.start(), s.end());
            symbol.setSignature(s.signature());
            symbols.save(symbol);
            if (!s.kind().equals("METHOD") && !s.kind().equals("CONSTRUCTOR")) types.put(s.qualifiedName(), symbol);
        }
        for (var c : analysis.chunks()) {
            RepositoryFile file = byPath.get(c.path());
            if (file == null) continue;
            CodeChunk chunk = new CodeChunk(file, c.index(), c.content(), c.content().length() / 4,
                    c.start(), c.end());
            chunk.setLanguage("Java");
            chunks.save(chunk);
        }
        for (var e : analysis.edges()) {
            CodeSymbol from = types.get(e.source()), to = types.get(e.target());
            if (from != null && to != null) {
                dependencies.save(new Dependency(from, to, DependencyType.valueOf(e.type())));
            }
        }
    }

    /** A crash leaves a RUNNING job behind, which would block re-indexing. Assumes one app instance. */
    @EventListener(ApplicationReadyEvent.class)
    void failInterruptedJobs() {
        jdbc.update("UPDATE indexing_jobs SET status = 'FAILED', completed_at = now(), "
                + "error_message = 'Interrupted by restart' WHERE status IN ('PENDING', 'RUNNING')");
    }

    private static String sha256(String text) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(text.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
