package com.devpilot.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

@Entity
@Table(name = "code_symbols")
public class CodeSymbol extends CreatedEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "repository_file_id", nullable = false, updatable = false)
    private RepositoryFile repositoryFile;

    @Column(name = "symbol_name", nullable = false)
    private String symbolName;

    @Enumerated(EnumType.STRING)
    @Column(name = "symbol_type", nullable = false)
    private SymbolType symbolType;

    @Column(name = "qualified_name", nullable = false)
    private String qualifiedName;

    @Column(name = "start_line", nullable = false)
    private int startLine;

    @Column(name = "end_line", nullable = false)
    private int endLine;

    @Column(name = "signature")
    private String signature;

    protected CodeSymbol() { }

    public CodeSymbol(RepositoryFile repositoryFile, String symbolName, SymbolType symbolType, String qualifiedName, int startLine, int endLine) {
        this.repositoryFile = repositoryFile;
        this.symbolName = symbolName;
        this.symbolType = symbolType;
        this.qualifiedName = qualifiedName;
        this.startLine = startLine;
        this.endLine = endLine;
    }

    public RepositoryFile getRepositoryFile() { return repositoryFile; }
    public String getSymbolName() { return symbolName; }
    public void setSymbolName(String symbolName) { this.symbolName = symbolName; }
    public SymbolType getSymbolType() { return symbolType; }
    public void setSymbolType(SymbolType symbolType) { this.symbolType = symbolType; }
    public String getQualifiedName() { return qualifiedName; }
    public void setQualifiedName(String qualifiedName) { this.qualifiedName = qualifiedName; }
    public int getStartLine() { return startLine; }
    public void setStartLine(int startLine) { this.startLine = startLine; }
    public int getEndLine() { return endLine; }
    public void setEndLine(int endLine) { this.endLine = endLine; }
    public String getSignature() { return signature; }
    public void setSignature(String signature) { this.signature = signature; }
}
