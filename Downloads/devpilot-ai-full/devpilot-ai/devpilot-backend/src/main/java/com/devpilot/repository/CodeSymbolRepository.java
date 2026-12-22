package com.devpilot.repository;

import com.devpilot.entity.*;
import java.util.*;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CodeSymbolRepository extends JpaRepository<CodeSymbol, UUID> {
    List<CodeSymbol> findByRepositoryFileIdOrderByStartLine(UUID repositoryFileId);
}
