package com.EnergyTracker.insight_service.Config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OllamaConfig {
    @Bean
    ChatClient chatClient(ChatClient.Builder chatClientBuilder) {

        return chatClientBuilder
                .defaultSystem(
                        "You are an expert in energy efficiency advisor." +
                                "Provide concise and practical advice to users on how to reduce " +
                                "their energy consumption on their usage patterns "
                ).build();
    }
}
