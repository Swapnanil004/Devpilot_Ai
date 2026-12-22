package com.devpilot.controller;

import com.devpilot.common.response.ApiResponse;
import com.devpilot.dto.*;
import com.devpilot.service.WorkspaceService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/workspaces")
public class WorkspaceController {
    private final WorkspaceService service;

    public WorkspaceController(WorkspaceService service) { this.service = service; }

    @PostMapping
    ResponseEntity<ApiResponse<WorkspaceResponse>> create(@Valid @RequestBody WorkspaceRequest request) {
        WorkspaceResponse created = service.create(request);
        return ResponseEntity.created(URI.create("/api/v1/workspaces/" + created.id())).body(ApiResponse.ok(created));
    }

    @GetMapping
    ApiResponse<PageResponse<WorkspaceResponse>> list(@RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(service.list(page, size));
    }

    @GetMapping("/{id}")
    ApiResponse<WorkspaceResponse> get(@PathVariable UUID id) { return ApiResponse.ok(service.get(id)); }

    @PutMapping("/{id}")
    ApiResponse<WorkspaceResponse> update(@PathVariable UUID id, @Valid @RequestBody WorkspaceRequest request) {
        return ApiResponse.ok(service.update(id, request));
    }

    @DeleteMapping("/{id}")
    ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
