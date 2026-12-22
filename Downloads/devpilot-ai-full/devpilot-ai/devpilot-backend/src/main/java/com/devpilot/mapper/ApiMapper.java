package com.devpilot.mapper;

import com.devpilot.dto.*;
import com.devpilot.entity.*;

public final class ApiMapper {
    private ApiMapper() { }

    public static WorkspaceResponse toResponse(Workspace w) {
        return new WorkspaceResponse(w.getId(), w.getName(), w.getDescription(), w.getCreatedAt(), w.getUpdatedAt());
    }

    public static RepositoryResponse toResponse(ProjectRepository r) {
        return new RepositoryResponse(r.getId(), r.getWorkspace().getId(), r.getName(), r.getFullName(),
                r.getDescription(), r.getProvider(), r.getDefaultBranch(), r.getRepositoryUrl(), r.getLanguage(),
                r.getVisibility(), r.getLatestIndexedCommit(), r.getCreatedAt(), r.getUpdatedAt());
    }

    public static IndexingJobResponse toResponse(IndexingJob j) {
        return new IndexingJobResponse(j.getId(), j.getRepository().getId(), j.getStatus(), j.getStartedAt(),
                j.getCompletedAt(), j.getErrorMessage(), j.getFilesProcessed(), j.getTotalFiles(), j.getCreatedAt());
    }
}
