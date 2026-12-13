package com.rebuild.backend.config.other;

import com.openai.client.OpenAIClient;
import com.openai.client.OpenAIClientAsync;
import com.openai.client.OpenAIClientImpl;
import com.openai.client.okhttp.OpenAIOkHttpClient;
import com.openai.client.okhttp.OpenAIOkHttpClientAsync;
import com.openai.models.ChatModel;
import com.openai.models.realtime.clientsecrets.ClientSecretCreateParams;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.dao.annotation.PersistenceExceptionTranslationPostProcessor;

@Configuration
public class MiscellaneousBeansConfig {

    @Bean
    public PersistenceExceptionTranslationPostProcessor hibernateTranslation(){
        return new PersistenceExceptionTranslationPostProcessor();
    }

    @Bean
    public OpenAIClient openAiClient(){
        return OpenAIOkHttpClient.builder().apiKey(
                System.getenv("OPENAI_API_KEY")
        ).build();
    }

    @Bean
    public OpenAIClientAsync openAiClientAsync(){
        return OpenAIOkHttpClientAsync.builder().apiKey(
                System.getenv("OPENAI_API_KEY"))
                .build();
    }


}
