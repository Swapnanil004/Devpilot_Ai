package com.devpilot.dto;

import com.devpilot.entity.Provider;
import com.devpilot.entity.Visibility;
import com.devpilot.validation.RepositoryUrl;
import jakarta.validation.constraints.*;

public record RepositoryRequest(
        @NotBlank @Size(max = 200) String name,
        @NotBlank @Size(max = 400) String fullName,
        @Size(max = 1000) String description,
        @NotNull Provider provider,
        @NotBlank @Size(max = 255) String defaultBranch,
        @NotBlank @Size(max = 2000) @RepositoryUrl String repositoryUrl,
        @Size(max = 50) String language,
        @NotNull Visibility visibility) { }
