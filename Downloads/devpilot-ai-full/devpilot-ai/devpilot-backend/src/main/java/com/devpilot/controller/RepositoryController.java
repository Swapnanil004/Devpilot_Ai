package com.devpilot.controller;

import com.devpilot.common.response.ApiResponse;
import com.devpilot.dto.*;
import com.devpilot.service.RepositoryService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
public class RepositoryController {
    private final RepositoryService service;

    public RepositoryController(RepositoryService service) { this.service = service; }

    @PostMapping("/workspaces/{workspaceId}/repositories")
    ResponseEntity<ApiResponse<RepositoryResponse>> create(@PathVariable UUID workspaceId,
            @Valid @RequestBody RepositoryRequest request) {
        RepositoryResponse created = service.create(workspaceId, request);
        return ResponseEntity.created(URI.create("/api/v1/repositories/" + created.id())).body(ApiResponse.ok(created));
    }

    @GetMapping("/workspaces/{workspaceId}/repositories")
    ApiResponse<PageResponse<RepositoryResponse>> list(@PathVariable UUID workspaceId,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(service.list(workspaceId, page, size));
    }

    @GetMapping("/repositories/{id}")
    ApiResponse<RepositoryResponse> get(@PathVariable UUID id) { return ApiResponse.ok(service.get(id)); }

    @DeleteMapping("/repositories/{id}")
    ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/repositories/{id}/indexing-jobs")
    ApiResponse<PageResponse<IndexingJobResponse>> jobs(@PathVariable UUID id,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(service.indexingJobs(id, page, size));
    }
}
