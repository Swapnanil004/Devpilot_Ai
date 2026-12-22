package com.devpilot.persistence;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.devpilot.entity.*;
import com.devpilot.repository.*;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;

class PersistenceTest extends AbstractPostgresTest {
    @Autowired WorkspaceRepository workspaces;
    @Autowired ProjectRepositoryJpaRepository repositories;
    @Autowired IndexingJobRepository jobs;
    @Autowired RepositoryFileRepository files;
    @Autowired CodeSymbolRepository symbols;
    @Autowired CodeChunkRepository chunks;
    @Autowired DependencyRepository dependencies;

    private ProjectRepository newRepo() {
        Workspace w = workspaces.save(new Workspace("team"));
        return repositories.save(new ProjectRepository(w, "app", "me/app", Provider.GITHUB, "main",
                "https://github.com/me/app", Visibility.PUBLIC));
    }

    private RepositoryFile newFile(ProjectRepository r) {
        return files.save(new RepositoryFile(r, "src/A.java", "A.java", "abc", 10));
    }

    @Test
    void persistsGraphAndCascadesOnDelete() {
        ProjectRepository repo = newRepo();
        RepositoryFile file = newFile(repo);
        CodeSymbol a = symbols.save(new CodeSymbol(file, "A", SymbolType.CLASS, "x.A", 1, 5));
        CodeSymbol b = symbols.save(new CodeSymbol(file, "B", SymbolType.CLASS, "x.B", 6, 9));
        dependencies.save(new Dependency(a, b, DependencyType.CALLS));
        chunks.save(new CodeChunk(file, 0, "class A {}", 3, 1, 1));
        jobs.save(new IndexingJob(repo, IndexingStatus.PENDING));

        assertThat(files.findByRepositoryIdAndFilePath(repo.getId(), "src/A.java")).isPresent();
        assertThat(dependencies.findByTargetSymbolId(b.getId()))
                .singleElement().extracting(d -> d.getSourceSymbol().getSymbolName()).isEqualTo("A");
        assertThat(workspaces.findAll().getFirst().getCreatedAt()).isNotNull();

        workspaces.deleteById(repo.getWorkspace().getId());

        for (String table : new String[] {"project_repositories", "repository_files", "code_symbols",
                "code_chunks", "dependencies", "indexing_jobs"}) {
            assertThat(jdbc.queryForObject("SELECT count(*) FROM " + table, Long.class)).isZero();
        }
    }

    @Test
    void rejectsDuplicateFilePath() {
        ProjectRepository repo = newRepo();
        newFile(repo);
        assertThatThrownBy(() -> newFile(repo)).isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void allowsOnlyOneActiveJob() {
        ProjectRepository repo = newRepo();
        jobs.save(new IndexingJob(repo, IndexingStatus.PENDING));
        assertThatThrownBy(() -> jobs.save(new IndexingJob(repo, IndexingStatus.RUNNING)))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void enforcesForeignKeys() {
        assertThatThrownBy(() -> jdbc.update(
                "INSERT INTO indexing_jobs (id, repository_id, status) VALUES (?, ?, 'PENDING')",
                UUID.randomUUID(), UUID.randomUUID()))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void rejectsSelfDependency() {
        CodeSymbol a = symbols.save(new CodeSymbol(newFile(newRepo()), "A", SymbolType.CLASS, "x.A", 1, 5));
        assertThatThrownBy(() -> dependencies.save(new Dependency(a, a, DependencyType.CALLS)))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void migrationAppliedAndVectorAvailable() {
        assertThat(jdbc.queryForObject("SELECT count(*) FROM flyway_schema_history "
                + "WHERE version = '2' AND success", Long.class)).isEqualTo(1);
        assertThat(jdbc.queryForObject("SELECT count(*) FROM pg_extension WHERE extname = 'vector'",
                Long.class)).isEqualTo(1);
    }
}
