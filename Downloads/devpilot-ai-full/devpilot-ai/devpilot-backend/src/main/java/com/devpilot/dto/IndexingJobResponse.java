package com.devpilot.dto;

import com.devpilot.entity.IndexingStatus;
import java.time.Instant;
import java.util.UUID;

public record IndexingJobResponse(UUID id, UUID repositoryId, IndexingStatus status, Instant startedAt,
        Instant completedAt, String errorMessage, int filesProcessed, int totalFiles, Instant createdAt) { }
