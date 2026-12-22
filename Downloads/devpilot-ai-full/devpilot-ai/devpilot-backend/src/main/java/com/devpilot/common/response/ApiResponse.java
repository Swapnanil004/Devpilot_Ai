package com.devpilot.common.response;

import com.devpilot.common.logging.RequestIdFilter;
import java.time.Instant;
import java.util.Map;
import org.slf4j.MDC;

/** The one envelope used by every /api/v1 response. */
public record ApiResponse<T>(boolean success, T data, ApiError error, String requestId, Instant timestamp) {

    public record ApiError(String code, String message, Map<String, String> fields) {
    }

    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<>(true, data, null, MDC.get(RequestIdFilter.MDC_KEY), Instant.now());
    }

    public static ApiResponse<Void> failure(String code, String message, Map<String, String> fields) {
        return new ApiResponse<>(false, null, new ApiError(code, message, fields),
                MDC.get(RequestIdFilter.MDC_KEY), Instant.now());
    }
}
