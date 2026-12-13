package com.rebuild.backend.service.util_services;

import com.openai.client.OpenAIClient;
import com.openai.client.OpenAIClientAsync;
import com.openai.models.embeddings.EmbeddingCreateParams;
import com.openai.models.embeddings.EmbeddingModel;
import com.openai.models.embeddings.EmbeddingValue;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


@Service
public class EmbeddingsService {

    private final OpenAIClient openAiClient;

    private final OpenAIClientAsync openAIClientAsync;

    @Autowired
    public EmbeddingsService(OpenAIClient openAiClient, OpenAIClientAsync openAIClientAsync) {
        this.openAiClient = openAiClient;
        this.openAIClientAsync = openAIClientAsync;
    }


}
