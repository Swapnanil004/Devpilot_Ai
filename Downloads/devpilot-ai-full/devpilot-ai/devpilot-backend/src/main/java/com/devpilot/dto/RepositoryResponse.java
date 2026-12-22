package com.devpilot.dto;

import com.devpilot.entity.Provider;
import com.devpilot.entity.Visibility;
import java.time.Instant;
import java.util.UUID;

public record RepositoryResponse(UUID id, UUID workspaceId, String name, String fullName, String description,
        Provider provider, String defaultBranch, String repositoryUrl, String language, Visibility visibility,
        String latestIndexedCommit, Instant createdAt, Instant updatedAt) { }
