package com.devpilot.entity;

import com.devpilot.common.entity.BaseEntity;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

@Entity
@Table(name = "repository_files")
public class RepositoryFile extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "repository_id", nullable = false, updatable = false)
    private ProjectRepository repository;

    @Column(name = "file_path", nullable = false)
    private String filePath;

    @Column(name = "file_name", nullable = false)
    private String fileName;

    @Column(name = "extension")
    private String extension;

    @Column(name = "language")
    private String language;

    @Column(name = "content_hash", nullable = false)
    private String contentHash;

    @Column(name = "file_size", nullable = false)
    private long fileSize;

    @Column(name = "last_indexed_at")
    private Instant lastIndexedAt;

    protected RepositoryFile() { }

    public RepositoryFile(ProjectRepository repository, String filePath, String fileName, String contentHash, long fileSize) {
        this.repository = repository;
        this.filePath = filePath;
        this.fileName = fileName;
        this.contentHash = contentHash;
        this.fileSize = fileSize;
    }

    public ProjectRepository getRepository() { return repository; }
    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }
    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }
    public String getExtension() { return extension; }
    public void setExtension(String extension) { this.extension = extension; }
    public String getLanguage() { return language; }
    public void setLanguage(String language) { this.language = language; }
    public String getContentHash() { return contentHash; }
    public void setContentHash(String contentHash) { this.contentHash = contentHash; }
    public long getFileSize() { return fileSize; }
    public void setFileSize(long fileSize) { this.fileSize = fileSize; }
    public Instant getLastIndexedAt() { return lastIndexedAt; }
    public void setLastIndexedAt(Instant lastIndexedAt) { this.lastIndexedAt = lastIndexedAt; }
}
