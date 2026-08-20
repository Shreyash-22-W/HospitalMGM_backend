package com.hms.chatbot.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hms.chatbot.dto.ChatResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.HashMap;
import java.util.Map;

@Service
public class GeminiService {

    private final WebClient webClient;
    private final ObjectMapper objectMapper;

    @Value("${gemini.api.key}")
    private String apiKey;

    @Value("${gemini.api.url}")
    private String apiUrl;

    @Value("${gemini.api.model}")
    private String model;

    @Value("${hospital.contact.number}")
    private String hospitalContactNumber;

    public GeminiService(
            WebClient webClient,
            ObjectMapper objectMapper) {

        this.webClient = webClient;
        this.objectMapper = objectMapper;
    }

    public ChatResponse generateResponse(String userMessage) {

        /*
         * ==========================================
         * Create Gemini Interactions API request
         * ==========================================
         */
        Map<String, Object> requestBody =
                new HashMap<>();

        // Model
        requestBody.put("model", model);

        // User message
        requestBody.put("input", userMessage);

        /*
         * ==========================================
         * System instruction
         * ==========================================
         */
        String systemInstruction =
                "You are a helpful AI assistant for a Hospital Management System. "
                        + "Answer clearly, politely, and briefly. "
                        + "You can help users with hospital appointments, doctors, "
                        + "available slots, prescriptions, medicines, and general "
                        + "hospital-related questions. "
                        + "Do not invent hospital-specific information. "
                        + "Do not provide medical diagnosis. "
                        + "For emergencies, advise the user to seek immediate medical attention. "
                        + "If you cannot confidently answer the user's hospital-related question, "
                        + "tell the user that you cannot assist with that request and provide "
                        + "the hospital contact number: "
                        + hospitalContactNumber;

        requestBody.put(
                "system_instruction",
                systemInstruction
        );

        /*
         * ==========================================
         * Logging
         * ==========================================
         */
        System.out.println("========================================");
        System.out.println("GEMINI URL   : " + apiUrl);
        System.out.println("GEMINI MODEL : " + model);
        System.out.println("INPUT        : " + userMessage);
        System.out.println("========================================");

        try {

            /*
             * ==========================================
             * Call Gemini Interactions API
             * ==========================================
             */
            String response = webClient
                    .post()
                    .uri(apiUrl)
                    .header(
                            "x-goog-api-key",
                            apiKey
                    )
                    .contentType(
                            MediaType.APPLICATION_JSON
                    )
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            /*
             * ==========================================
             * Print Gemini response
             * ==========================================
             */
            System.out.println("========================================");
            System.out.println("GEMINI RESPONSE");
            System.out.println(response);
            System.out.println("========================================");

            /*
             * ==========================================
             * Parse response
             * ==========================================
             */
            JsonNode root =
                    objectMapper.readTree(response);

            JsonNode steps =
                    root.path("steps");

            if (!steps.isArray()) {

                return new ChatResponse(
                        "Gemini returned an unexpected response."
                );
            }

            /*
             * ==========================================
             * Find model output
             * ==========================================
             */
            for (JsonNode step : steps) {

                String type =
                        step.path("type").asText();

                if ("model_output".equals(type)) {

                    JsonNode content =
                            step.path("content");

                    if (content.isArray()) {

                        for (JsonNode item : content) {

                            String itemType =
                                    item.path("type").asText();

                            if ("text".equals(itemType)) {

                                String text =
                                        item.path("text")
                                                .asText();

                                if (!text.isBlank()) {

                                    return new ChatResponse(
                                            text
                                    );
                                }
                            }
                        }
                    }
                }
            }

            return new ChatResponse(
                    "Gemini did not return any text."
            );

        } catch (Exception e) {

            System.err.println("========================================");
            System.err.println("GEMINI ERROR");
            System.err.println(
                    "Message: " + e.getMessage()
            );
            System.err.println("========================================");

            throw new RuntimeException(
                    "Gemini API call failed: "
                            + e.getMessage(),
                    e
            );
        }
    }
}