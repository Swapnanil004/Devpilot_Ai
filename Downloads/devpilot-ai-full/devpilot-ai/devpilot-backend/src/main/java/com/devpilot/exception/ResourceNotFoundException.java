package com.devpilot.exception;

import com.devpilot.common.error.ApiException;
import org.springframework.http.HttpStatus;

public class ResourceNotFoundException extends ApiException {
    public ResourceNotFoundException(String resource, Object id) { super(HttpStatus.NOT_FOUND, resource + " not found: " + id); }
}
