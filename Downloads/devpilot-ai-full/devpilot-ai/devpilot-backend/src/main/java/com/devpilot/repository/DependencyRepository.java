package com.devpilot.repository;

import com.devpilot.entity.*;
import java.util.*;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;

public interface DependencyRepository extends JpaRepository<Dependency, UUID> {
    /** Reverse lookup, the basis of change impact analysis. Fetches sources to avoid N+1 queries. */
    @EntityGraph(attributePaths = "sourceSymbol")
    List<Dependency> findByTargetSymbolId(UUID targetSymbolId);
}
