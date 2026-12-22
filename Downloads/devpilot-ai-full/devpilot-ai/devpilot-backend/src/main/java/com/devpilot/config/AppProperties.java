package com.devpilot.config;

import jakarta.validation.constraints.NotEmpty;
import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/** Typed, validated settings: the application fails at startup if they are wrong. */
@Validated
@ConfigurationProperties(prefix = "app")
public record AppProperties(@NotEmpty List<String> corsAllowedOrigins) {
}
