package com.devpilot.common.system;

import com.devpilot.common.response.ApiResponse;
import com.devpilot.common.system.dto.EchoRequest;
import com.devpilot.common.system.dto.SystemInfo;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/system")
public class SystemController {

    private final SystemService systemService;

    public SystemController(SystemService systemService) {
        this.systemService = systemService;
    }

    @GetMapping("/info")
    public ApiResponse<SystemInfo> info() {
        return ApiResponse.ok(systemService.info());
    }

    /** Demonstrates DTO validation. Remove once Phase 3 adds real request bodies. */
    @PostMapping("/echo")
    public ApiResponse<EchoRequest> echo(@Valid @RequestBody EchoRequest request) {
        return ApiResponse.ok(request);
    }
}
