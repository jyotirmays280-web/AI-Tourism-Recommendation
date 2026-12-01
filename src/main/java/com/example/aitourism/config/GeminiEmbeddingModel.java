package com.example.aitourism.config;

import com.google.genai.Client;
import com.google.genai.types.ContentEmbedding;
import com.google.genai.types.EmbedContentConfig;
import com.google.genai.types.EmbedContentResponse;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.Embedding;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.embedding.EmbeddingRequest;
import org.springframework.ai.embedding.EmbeddingResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.List;

@Configuration
public class GeminiEmbeddingModel {

    @Bean
    public EmbeddingModel embeddingModel(
            @Value("${spring.ai.google.genai.api-key}") String apiKey,
            @Value("${spring.ai.google.genai.embedding.text.options.model:gemini-embedding-001}") String model,
            @Value("${app.vectorstore.dimensions:1536}") int dimensions) {
        Client client = Client.builder().apiKey(apiKey).build();
        EmbedContentConfig config = EmbedContentConfig.builder()
                .outputDimensionality(dimensions)
                .build();

        return new EmbeddingModel() {
            @Override
            public EmbeddingResponse call(EmbeddingRequest request) {
                List<String> texts = request.getInstructions();
                if (texts.isEmpty()) {
                    return new EmbeddingResponse(List.of());
                }

                EmbedContentResponse response = client.models.embedContent(model, texts, config);
                List<ContentEmbedding> vectors = response.embeddings()
                        .orElseThrow(() -> new IllegalStateException("Gemini returned no embeddings"));
                if (vectors.size() != texts.size()) {
                    throw new IllegalStateException("Gemini returned a different number of embeddings than requested");
                }

                List<Embedding> embeddings = new ArrayList<>(vectors.size());
                for (int i = 0; i < vectors.size(); i++) {
                    List<Float> values = vectors.get(i).values()
                            .orElseThrow(() -> new IllegalStateException("Gemini returned an empty embedding"));
                    if (values.size() != dimensions) {
                        throw new IllegalStateException("Gemini returned an embedding with an unexpected dimension");
                    }
                    float[] output = new float[values.size()];
                    for (int j = 0; j < values.size(); j++) {
                        output[j] = values.get(j);
                    }
                    embeddings.add(new Embedding(output, i));
                }
                return new EmbeddingResponse(embeddings);
            }

            @Override
            public float[] embed(Document document) {
                return embed(document.getContent());
            }

            @Override
            public int dimensions() {
                return dimensions;
            }
        };
    }
}
