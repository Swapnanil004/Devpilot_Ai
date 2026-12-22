package com.devpilot.repository;

import com.devpilot.entity.*;
import java.util.*;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RepositoryFileRepository extends JpaRepository<RepositoryFile, UUID> {
    Optional<RepositoryFile> findByRepositoryIdAndFilePath(UUID repositoryId, String filePath);
}
