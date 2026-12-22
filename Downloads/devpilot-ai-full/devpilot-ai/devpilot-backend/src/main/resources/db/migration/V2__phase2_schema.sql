CREATE TABLE workspaces (
    id          uuid PRIMARY KEY,
    name        varchar(100)  NOT NULL CHECK (btrim(name) <> ''),
    description varchar(1000),
    created_at  timestamptz   NOT NULL DEFAULT now(),
    updated_at  timestamptz   NOT NULL DEFAULT now()
);

CREATE TABLE project_repositories (
    id                    uuid PRIMARY KEY,
    workspace_id          uuid          NOT NULL REFERENCES workspaces(id) ON DELETE CASCADE,
    name                  varchar(200)  NOT NULL,
    full_name             varchar(400)  NOT NULL,
    description           varchar(1000),
    provider              varchar(20)   NOT NULL CHECK (provider IN ('GITHUB','GITLAB','BITBUCKET')),
    default_branch        varchar(255)  NOT NULL,
    repository_url        varchar(2000) NOT NULL,
    language              varchar(50),
    visibility            varchar(20)   NOT NULL CHECK (visibility IN ('PUBLIC','PRIVATE','INTERNAL')),
    latest_indexed_commit varchar(64),
    created_at            timestamptz   NOT NULL DEFAULT now(),
    updated_at            timestamptz   NOT NULL DEFAULT now()
);
CREATE UNIQUE INDEX uk_repo_workspace_provider_fullname
    ON project_repositories (workspace_id, provider, lower(full_name));

CREATE TABLE indexing_jobs (
    id              uuid PRIMARY KEY,
    repository_id   uuid        NOT NULL REFERENCES project_repositories(id) ON DELETE CASCADE,
    status          varchar(20) NOT NULL CHECK (status IN ('PENDING','RUNNING','COMPLETED','FAILED','CANCELLED')),
    started_at      timestamptz,
    completed_at    timestamptz,
    error_message   text,
    files_processed integer     NOT NULL DEFAULT 0 CHECK (files_processed >= 0),
    total_files     integer     NOT NULL DEFAULT 0 CHECK (total_files >= 0),
    created_at      timestamptz NOT NULL DEFAULT now(),
    CHECK (files_processed <= total_files),
    CHECK (completed_at IS NULL OR started_at IS NULL OR completed_at >= started_at)
);
CREATE INDEX ix_jobs_repo_created ON indexing_jobs (repository_id, created_at DESC);
CREATE UNIQUE INDEX uk_jobs_one_active ON indexing_jobs (repository_id)
    WHERE status IN ('PENDING','RUNNING');

CREATE TABLE repository_files (
    id              uuid PRIMARY KEY,
    repository_id   uuid          NOT NULL REFERENCES project_repositories(id) ON DELETE CASCADE,
    file_path       varchar(2000) NOT NULL,
    file_name       varchar(255)  NOT NULL,
    extension       varchar(30),
    language        varchar(50),
    content_hash    varchar(64)   NOT NULL,
    file_size       bigint        NOT NULL CHECK (file_size >= 0),
    last_indexed_at timestamptz,
    created_at      timestamptz   NOT NULL DEFAULT now(),
    updated_at      timestamptz   NOT NULL DEFAULT now(),
    CONSTRAINT uk_file_repo_path UNIQUE (repository_id, file_path)
);

CREATE TABLE code_symbols (
    id                 uuid PRIMARY KEY,
    repository_file_id uuid          NOT NULL REFERENCES repository_files(id) ON DELETE CASCADE,
    symbol_name        varchar(500)  NOT NULL,
    symbol_type        varchar(20)   NOT NULL CHECK (symbol_type IN
        ('CLASS','INTERFACE','ENUM','RECORD','ANNOTATION','METHOD','CONSTRUCTOR','FIELD')),
    qualified_name     varchar(1500) NOT NULL,
    start_line         integer       NOT NULL CHECK (start_line >= 1),
    end_line           integer       NOT NULL,
    signature          text,
    created_at         timestamptz   NOT NULL DEFAULT now(),
    CHECK (end_line >= start_line),
    CONSTRAINT uk_symbol UNIQUE (repository_file_id, symbol_type, qualified_name, start_line)
);
CREATE INDEX ix_symbols_qualified_name ON code_symbols (qualified_name);

CREATE TABLE code_chunks (
    id                 uuid PRIMARY KEY,
    repository_file_id uuid        NOT NULL REFERENCES repository_files(id) ON DELETE CASCADE,
    chunk_index        integer     NOT NULL CHECK (chunk_index >= 0),
    content            text        NOT NULL,
    token_count        integer     NOT NULL CHECK (token_count >= 0),
    language           varchar(50),
    start_line         integer     NOT NULL CHECK (start_line >= 1),
    end_line           integer     NOT NULL,
    created_at         timestamptz NOT NULL DEFAULT now(),
    CHECK (end_line >= start_line),
    CONSTRAINT uk_chunk UNIQUE (repository_file_id, chunk_index)
);

CREATE TABLE dependencies (
    id               uuid PRIMARY KEY,
    source_symbol_id uuid        NOT NULL REFERENCES code_symbols(id) ON DELETE CASCADE,
    target_symbol_id uuid        NOT NULL REFERENCES code_symbols(id) ON DELETE CASCADE,
    dependency_type  varchar(20) NOT NULL CHECK (dependency_type IN
        ('IMPORTS','EXTENDS','IMPLEMENTS','CALLS','INJECTS','REFERENCES','ANNOTATED_WITH')),
    created_at       timestamptz NOT NULL DEFAULT now(),
    CONSTRAINT ck_dependency_not_self CHECK (source_symbol_id <> target_symbol_id),
    CONSTRAINT uk_dependency UNIQUE (source_symbol_id, target_symbol_id, dependency_type)
);
CREATE INDEX ix_dependencies_target ON dependencies (target_symbol_id);
