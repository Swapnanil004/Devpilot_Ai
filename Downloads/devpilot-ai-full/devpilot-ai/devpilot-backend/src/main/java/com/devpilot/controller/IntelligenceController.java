package com.devpilot.controller;

import com.devpilot.common.response.ApiResponse;
import com.devpilot.dto.IndexingJobResponse;
import com.devpilot.service.*;
import com.devpilot.service.AssistantService.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;
import java.util.UUID;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/repositories/{id}")
public class IntelligenceController {
    public record AskRequest(@NotBlank @Size(max = 500) String question) { }
    public record AssistRequest(@NotBlank String filePath, @NotNull Mode mode) { }

    private final IndexingService indexing;
    private final AssistantService assistant;

    public IntelligenceController(IndexingService indexing, AssistantService assistant) {
        this.indexing = indexing;
        this.assistant = assistant;
    }

    @PostMapping("/index")
    ApiResponse<IndexingJobResponse> index(@PathVariable UUID id) { return ApiResponse.ok(indexing.index(id)); }

    @GetMapping("/files")
    ApiResponse<List<String>> files(@PathVariable UUID id) { return ApiResponse.ok(assistant.files(id)); }

    @PostMapping("/ask")
    ApiResponse<Answer> ask(@PathVariable UUID id, @Valid @RequestBody AskRequest r) {
        return ApiResponse.ok(assistant.ask(id, r.question()));
    }

    @PostMapping("/assist")
    ApiResponse<Answer> assist(@PathVariable UUID id, @Valid @RequestBody AssistRequest r) {
        return ApiResponse.ok(assistant.assist(id, r.filePath(), r.mode()));
    }

    @GetMapping("/impact")
    ApiResponse<List<Affected>> impact(@PathVariable UUID id, @RequestParam String type) {
        return ApiResponse.ok(assistant.impact(id, type));
    }
}
