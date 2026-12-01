package com.example.aitourism.config;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.PgVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * RAG Layer.
 * Configures PostgreSQL pgvector as the Spring AI VectorStore.
 */
@Configuration
public class VectorStoreConfig {

    @Value("${app.vectorstore.table-name:document_chunk}")
    private String tableName;

    @Value("${app.vectorstore.dimensions:1536}")
    private int embeddingDimensions;

    @Bean
    @Profile("!test & !chroma")
    public VectorStore pgVectorStore(JdbcTemplate jdbcTemplate, EmbeddingModel embeddingModel) {
        // Use the concrete PgVectorStore constructor available in spring-ai 1.0.0-M3.
        // constructor: PgVectorStore(String tableName, JdbcTemplate jdbcTemplate, EmbeddingModel embeddingModel,
        //                            int dimensions, PgDistanceType distanceType, boolean initializeSchema,
        //                            PgIndexType indexType, boolean createIndex)
        return new PgVectorStore(tableName, jdbcTemplate, embeddingModel,
                embeddingDimensions, PgVectorStore.PgDistanceType.COSINE_DISTANCE,
                true, PgVectorStore.PgIndexType.HNSW, true);
    }

}