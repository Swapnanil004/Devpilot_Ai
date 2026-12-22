package com.devpilot.repository;

import com.devpilot.entity.*;
import java.util.*;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProjectRepositoryJpaRepository extends JpaRepository<ProjectRepository, UUID> {
    Page<ProjectRepository> findByWorkspaceId(UUID workspaceId, Pageable pageable);

    boolean existsByWorkspaceIdAndProviderAndFullNameIgnoreCase(UUID workspaceId, Provider provider, String fullName);
}
