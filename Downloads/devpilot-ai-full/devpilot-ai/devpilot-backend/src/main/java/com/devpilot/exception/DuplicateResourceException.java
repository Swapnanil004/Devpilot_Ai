package com.devpilot.exception;

import com.devpilot.common.error.ApiException;
import org.springframework.http.HttpStatus;

public class DuplicateResourceException extends ApiException {
    public DuplicateResourceException(String message) { super(HttpStatus.CONFLICT, message); }
}
