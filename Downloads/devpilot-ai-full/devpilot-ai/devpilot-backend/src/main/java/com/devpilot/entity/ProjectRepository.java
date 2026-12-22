package com.devpilot.entity;

import com.devpilot.common.entity.BaseEntity;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

@Entity
@Table(name = "project_repositories")
public class ProjectRepository extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "workspace_id", nullable = false, updatable = false)
    private Workspace workspace;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "full_name", nullable = false)
    private String fullName;

    @Column(name = "description")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "provider", nullable = false)
    private Provider provider;

    @Column(name = "default_branch", nullable = false)
    private String defaultBranch;

    @Column(name = "repository_url", nullable = false)
    private String repositoryUrl;

    @Column(name = "language")
    private String language;

    @Enumerated(EnumType.STRING)
    @Column(name = "visibility", nullable = false)
    private Visibility visibility;

    @Column(name = "latest_indexed_commit")
    private String latestIndexedCommit;

    protected ProjectRepository() { }

    public ProjectRepository(Workspace workspace, String name, String fullName, Provider provider, String defaultBranch, String repositoryUrl, Visibility visibility) {
        this.workspace = workspace;
        this.name = name;
        this.fullName = fullName;
        this.provider = provider;
        this.defaultBranch = defaultBranch;
        this.repositoryUrl = repositoryUrl;
        this.visibility = visibility;
    }

    public Workspace getWorkspace() { return workspace; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Provider getProvider() { return provider; }
    public void setProvider(Provider provider) { this.provider = provider; }
    public String getDefaultBranch() { return defaultBranch; }
    public void setDefaultBranch(String defaultBranch) { this.defaultBranch = defaultBranch; }
    public String getRepositoryUrl() { return repositoryUrl; }
    public void setRepositoryUrl(String repositoryUrl) { this.repositoryUrl = repositoryUrl; }
    public String getLanguage() { return language; }
    public void setLanguage(String language) { this.language = language; }
    public Visibility getVisibility() { return visibility; }
    public void setVisibility(Visibility visibility) { this.visibility = visibility; }
    public String getLatestIndexedCommit() { return latestIndexedCommit; }
    public void setLatestIndexedCommit(String latestIndexedCommit) { this.latestIndexedCommit = latestIndexedCommit; }
}
