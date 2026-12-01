-- V3__enable_pgvector_extension.sql
-- RAG Layer.
-- Enables the pgvector extension so Spring AI's PgVectorStore can create
-- its embedding table (see config/VectorStoreConfig.java,
-- initialize-schema: true in application.yml) with a native `vector`
-- column type. Must run before the app's first startup against a fresh
-- database — Flyway ordering (V1 schema -> V2 reference data -> V3 here)
-- guarantees that.
CREATE EXTENSION IF NOT EXISTS vector;
