package com.devpilot.service;

import com.devpilot.dto.*;
import com.devpilot.entity.Workspace;
import com.devpilot.exception.ResourceNotFoundException;
import com.devpilot.mapper.ApiMapper;
import com.devpilot.repository.WorkspaceRepository;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class WorkspaceService {
    private final WorkspaceRepository workspaces;

    public WorkspaceService(WorkspaceRepository workspaces) { this.workspaces = workspaces; }

    @Transactional
    public WorkspaceResponse create(WorkspaceRequest request) {
        Workspace workspace = new Workspace(request.name().strip());
        workspace.setDescription(request.description());
        return ApiMapper.toResponse(workspaces.saveAndFlush(workspace));
    }

    public PageResponse<WorkspaceResponse> list(int page, int size) {
        return PageResponse.of(workspaces.findAll(Pages.newestFirst(page, size)), ApiMapper::toResponse);
    }

    public WorkspaceResponse get(UUID id) { return ApiMapper.toResponse(find(id)); }

    @Transactional
    public WorkspaceResponse update(UUID id, WorkspaceRequest request) {
        Workspace workspace = find(id);
        workspace.setName(request.name().strip());
        workspace.setDescription(request.description());
        workspaces.flush(); // runs auditing so the response has the new updatedAt
        return ApiMapper.toResponse(workspace);
    }

    @Transactional
    public void delete(UUID id) { workspaces.delete(find(id)); } // children cascade in the database

    private Workspace find(UUID id) {
        return workspaces.findById(id).orElseThrow(() -> new ResourceNotFoundException("Workspace", id));
    }
}
