package com.devpilot.repository;

import com.devpilot.entity.*;
import java.util.*;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CodeChunkRepository extends JpaRepository<CodeChunk, UUID> {
    List<CodeChunk> findByRepositoryFileIdOrderByChunkIndex(UUID repositoryFileId);
}
