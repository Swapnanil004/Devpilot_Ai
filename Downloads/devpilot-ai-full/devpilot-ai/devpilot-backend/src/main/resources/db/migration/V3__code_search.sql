ALTER TABLE code_chunks ADD COLUMN search tsvector GENERATED ALWAYS AS (
    to_tsvector('simple', content || ' ' || regexp_replace(content, '([a-z])([A-Z])', '\1 \2', 'g'))) STORED;
CREATE INDEX ix_chunks_search ON code_chunks USING gin (search);
