package com.devpilot.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

@Entity
@Table(name = "dependencies")
public class Dependency extends CreatedEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "source_symbol_id", nullable = false, updatable = false)
    private CodeSymbol sourceSymbol;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "target_symbol_id", nullable = false, updatable = false)
    private CodeSymbol targetSymbol;

    @Enumerated(EnumType.STRING)
    @Column(name = "dependency_type", nullable = false)
    private DependencyType dependencyType;

    protected Dependency() { }

    public Dependency(CodeSymbol sourceSymbol, CodeSymbol targetSymbol, DependencyType dependencyType) {
        this.sourceSymbol = sourceSymbol;
        this.targetSymbol = targetSymbol;
        this.dependencyType = dependencyType;
    }

    public CodeSymbol getSourceSymbol() { return sourceSymbol; }
    public CodeSymbol getTargetSymbol() { return targetSymbol; }
    public DependencyType getDependencyType() { return dependencyType; }
    public void setDependencyType(DependencyType dependencyType) { this.dependencyType = dependencyType; }
}
