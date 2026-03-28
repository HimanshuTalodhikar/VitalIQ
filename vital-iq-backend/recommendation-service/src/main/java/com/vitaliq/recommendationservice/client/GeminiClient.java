package com.vitaliq.recommendationservice.client;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vitaliq.recommendationservice.dto.AnalysisEvent;
import com.vitaliq.recommendationservice.entity.Recommendation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;

@Component
@Slf4j
@RequiredArgsConstructor
public class GeminiClient {

    @Value("${gemini.api.key}")
    private String apiKey;

    @Value("${gemini.api.url}")
    private String apiUrl;

    private final ObjectMapper objectMapper;
    private final RestTemplate restTemplate = new RestTemplate();

    public Recommendation generateRecommendations(AnalysisEvent event) {
        String prompt = buildPrompt(event);
        
        String requestBody = createRequestBody(prompt);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<String> request = new HttpEntity<>(requestBody, headers);
        String fullUrl = apiUrl + "?key=" + apiKey;

        try {
            log.info("Calling Gemini API for recommendations for user: {}", event.getUserId());
            ResponseEntity<String> response = restTemplate.exchange(
                    fullUrl,
                    HttpMethod.POST,
                    request,
                    String.class
            );

            return parseResponse(response.getBody(), event);

        } catch (Exception e) {
            log.error("Error calling Gemini API for recommendations: {}", e.getMessage(), e);
            return createFallbackResult(event);
        }
    }

    private String buildPrompt(AnalysisEvent event) {
        return "You are an expert AI health & fitness coach. Based on the following user health analysis, " +
               "generate a personalized recommendation plan. \n" +
               "Health Score: " + event.getOverallHealthScore() + "\n" +
               "Anomalies: " + event.getIdentifiedAnomalies() + "\n" +
               "Deficiencies: " + event.getNutritionalDeficiencies() + "\n" +
               "Risk Factors: " + event.getRiskFactors() + "\n\n" +
               "You MUST respond ONLY with a raw JSON object and no surrounding markdown. " +
               "The JSON MUST have the following strict keys: 'dietPlan', 'workoutPlan', and 'lifestyleChanges'. " +
               "Keep the recommendations actionable and clear.";
    }

    private String createRequestBody(String prompt) {
        try {
            String jsonTemplate = "{\"contents\": [{\"parts\":[{\"text\": %s}]}]}";
            String escapedPrompt = objectMapper.writeValueAsString(prompt);
            return String.format(jsonTemplate, escapedPrompt);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to create Gemini request body", e);
        }
    }

    private Recommendation parseResponse(String responseBody, AnalysisEvent event) {
        try {
            JsonNode rootNode = objectMapper.readTree(responseBody);
            JsonNode candidates = rootNode.path("candidates");
            if (candidates.isArray() && !candidates.isEmpty()) {
                JsonNode parts = candidates.get(0).path("content").path("parts");
                if (parts.isArray() && !parts.isEmpty()) {
                    String textResponse = parts.get(0).path("text").asText();
                    
                    if (textResponse.startsWith("```json")) {
                        textResponse = textResponse.substring(7);
                    }
                    if (textResponse.endsWith("```")) {
                        textResponse = textResponse.substring(0, textResponse.length() - 3);
                    }
                    textResponse = textResponse.trim();
                    
                    JsonNode resultNode = objectMapper.readTree(textResponse);
                    
                    return Recommendation.builder()
                            .userId(event.getUserId())
                            .analysisId(String.valueOf(event.getId()))
                            .dietPlan(resultNode.path("dietPlan").asText("General balanced diet recommended."))
                            .workoutPlan(resultNode.path("workoutPlan").asText("Standard 30 mins cardiovascular exercise."))
                            .lifestyleChanges(resultNode.path("lifestyleChanges").asText("Maintain healthy sleep habits."))
                            .createdAt(LocalDateTime.now())
                            .build();
                }
            }
        } catch (Exception e) {
            log.error("Failed to parse Gemini response: {}", responseBody, e);
        }
        return createFallbackResult(event);
    }
    
    private Recommendation createFallbackResult(AnalysisEvent event) {
        return Recommendation.builder()
                .userId(event.getUserId())
                .analysisId(String.valueOf(event.getId()))
                .dietPlan("Fallback Diet Plan - AI Service Unavailable")
                .workoutPlan("Fallback Workout Plan - AI Service Unavailable")
                .lifestyleChanges("Fallback Lifestyle Plan - AI Service Unavailable")
                .createdAt(LocalDateTime.now())
                .build();
    }
}
