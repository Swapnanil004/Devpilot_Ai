package com.devpilot.service;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

final class Pages {
    private Pages() { }

    static PageRequest newestFirst(int page, int size) {
        return PageRequest.of(Math.max(page, 0), Math.clamp(size, 1, 100),
                Sort.by(Sort.Direction.DESC, "createdAt", "id"));
    }
}
