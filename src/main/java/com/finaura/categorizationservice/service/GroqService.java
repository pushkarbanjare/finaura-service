package com.finaura.categorizationservice.service;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
public class GroqService {
    private static final Logger log = LoggerFactory.getLogger(GroqService.class);
    private final WebClient webClient;

    public GroqService(@Value("${groq.api.key}") String apiKey) {
        this.webClient = WebClient.builder()
                .baseUrl("https://api.groq.com/openai/v1")
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

    @SuppressWarnings("unchecked")
    public String categorizeExpense(String item, String merchant, String notes) {
        log.debug("Groq request — item: {}, merchant: {}, notes: {}", item, merchant, notes);

        String prompt = 
        """
            Categorize the expense into EXACTLY ONE category.

            Allowed Categories:
            Housing & Utilities
            Food & Essentials
            Transport & Travel
            Health & Wellness
            Personal & Lifestyle
            Financial & Others

            Expense:
            Item: %s
            Merchant: %s
            Notes: %s

            Rules:
            - Return only the category name
            - No explanation
            - No punctuation
            - No extra words
        """.formatted(item, merchant, notes);

        Map<String, Object> requestBody = Map.of("model", "openai/gpt-oss-120b", "messages", List.of(Map.of("role", "user", "content", prompt)), "temperature", 0);
        
        Map<String, Object> response = webClient.post()
                    .uri("/chat/completions")
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .timeout(Duration.ofSeconds(30))
                    .block();
        if (response == null) throw new RuntimeException("Groq returned null response");

        log.debug("Groq raw response: {}", response);

        List<Map<String, Object>> choices = (List<Map<String, Object>>) response.get("choices");
        if(choices == null) throw new RuntimeException("No choices returned by Groq");

        Map<String, Object> message = (Map<String, Object>) choices.get(0).get("message");
        if(message == null) throw new RuntimeException("No message found in Groq Response");

        String category = message.get("content").toString().trim();
        log.debug("Resolved category: {}", category);

        return category;
    }
}