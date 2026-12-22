package com.devpilot.repository;

import com.devpilot.entity.*;
import java.util.*;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IndexingJobRepository extends JpaRepository<IndexingJob, UUID> {
    Page<IndexingJob> findByRepositoryId(UUID repositoryId, Pageable pageable);
}
