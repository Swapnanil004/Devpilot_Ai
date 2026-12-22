package com.devpilot.service;

import com.devpilot.dto.*;
import com.devpilot.entity.ProjectRepository;
import com.devpilot.entity.Workspace;
import com.devpilot.exception.*;
import com.devpilot.mapper.ApiMapper;
import com.devpilot.repository.*;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class RepositoryService {
    private final ProjectRepositoryJpaRepository repositories;
    private final WorkspaceRepository workspaces;
    private final IndexingJobRepository jobs;

    public RepositoryService(ProjectRepositoryJpaRepository repositories, WorkspaceRepository workspaces,
            IndexingJobRepository jobs) {
        this.repositories = repositories;
        this.workspaces = workspaces;
        this.jobs = jobs;
    }

    @Transactional
    public RepositoryResponse create(UUID workspaceId, RepositoryRequest r) {
        Workspace workspace = workspaces.findById(workspaceId)
                .orElseThrow(() -> new ResourceNotFoundException("Workspace", workspaceId));
        if (repositories.existsByWorkspaceIdAndProviderAndFullNameIgnoreCase(workspaceId, r.provider(), r.fullName())) {
            throw new DuplicateResourceException("Repository already exists in this workspace: " + r.fullName());
        }
        ProjectRepository entity = new ProjectRepository(workspace, r.name(), r.fullName(), r.provider(),
                r.defaultBranch(), r.repositoryUrl(), r.visibility());
        entity.setDescription(r.description());
        entity.setLanguage(r.language());
        // The unique index still protects against two concurrent requests.
        return ApiMapper.toResponse(repositories.saveAndFlush(entity));
    }

    public PageResponse<RepositoryResponse> list(UUID workspaceId, int page, int size) {
        if (!workspaces.existsById(workspaceId)) throw new ResourceNotFoundException("Workspace", workspaceId);
        return PageResponse.of(repositories.findByWorkspaceId(workspaceId, Pages.newestFirst(page, size)),
                ApiMapper::toResponse);
    }

    public RepositoryResponse get(UUID id) { return ApiMapper.toResponse(find(id)); }

    @Transactional
    public void delete(UUID id) { repositories.delete(find(id)); }

    public PageResponse<IndexingJobResponse> indexingJobs(UUID id, int page, int size) {
        find(id);
        return PageResponse.of(jobs.findByRepositoryId(id, Pages.newestFirst(page, size)), ApiMapper::toResponse);
    }

    private ProjectRepository find(UUID id) {
        return repositories.findById(id).orElseThrow(() -> new ResourceNotFoundException("Repository", id));
    }
}
