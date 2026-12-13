
package com.intellichat.service;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import tools.jackson.databind.JsonNode;

@Service
public class AIService {

    @Value("${gemini.api.key}")
    private String apiKey;

    @Value("${gemini.api.model}")
    private String model;

    private final RestClient restClient = RestClient.create();

    public String generateResponse(String message) {

        String url =
            "https://generativelanguage.googleapis.com/v1beta/models/"
            + model + ":generateContent";

        Map<String, Object> requestBody = Map.of(
            "contents", List.of(
                Map.of(
                    "role", "user",
                    "parts", List.of(
                        Map.of("text", message)
                    )
                )
            )
        );

        try {
            JsonNode response = restClient.post()
                .uri(url)
                .header("x-goog-api-key", apiKey)
                .contentType(MediaType.APPLICATION_JSON)
                .body(requestBody)
                .retrieve()
                .body(JsonNode.class);

            if (response == null) {
                throw new IllegalStateException(
                    "Empty response from Gemini"
                );
            }

            JsonNode candidates = response.path("candidates");

            if (!candidates.isArray() || candidates.size() == 0) {
                throw new IllegalStateException(
                    "Gemini did not generate an answer"
                );
            }

            JsonNode parts = candidates.get(0)
                .path("content")
                .path("parts");

            StringBuilder answer = new StringBuilder();

            if (parts.isArray()) {
                for (JsonNode part : parts) {
                    if (part.hasNonNull("text")) {
                        answer.append(
                            part.get("text").asString()
                        );
                    }
                }
            }

            if (answer.isEmpty()) {
                throw new IllegalStateException(
                    "No text received from Gemini"
                );
            }

            return answer.toString();

        } catch (RestClientResponseException e) {

            throw new IllegalStateException(
                "Gemini API error: HTTP "
                + e.getStatusCode().value(), e
            );
        }
    }
}
