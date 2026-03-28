package com.vitaliq.analysisservice.client;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vitaliq.analysisservice.dto.ReportEvent;
import com.vitaliq.analysisservice.entity.BloodAnalysisResult;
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

    public BloodAnalysisResult analyzeBloodReport(ReportEvent event) {
        String prompt = buildPrompt(event);
        
        String requestBody = createRequestBody(prompt);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<String> request = new HttpEntity<>(requestBody, headers);

        String fullUrl = apiUrl + "?key=" + apiKey;

        try {
            log.info("Calling Gemini API for report analysis: {}", event.getId());
            ResponseEntity<String> response = restTemplate.exchange(
                    fullUrl,
                    HttpMethod.POST,
                    request,
                    String.class
            );

            return parseResponse(response.getBody(), event);

        } catch (Exception e) {
            log.error("Error calling Gemini API for report analysis: {}", e.getMessage(), e);
            return createFallbackResult(event);
        }
    }

    private String buildPrompt(ReportEvent event) {
        return "You are an expert AI hematologist. We received a blood work report file named: '" + event.getOriginalFileName() + "' " +
               "for user ID '" + event.getUserId() + "'. Since OCR text extraction is pending, " +
               "generate a highly realistic, plausible synthetic blood analysis result for this user based on typical adult checkup data. " +
               "You MUST respond ONLY with a raw JSON object and no surrounding markdown. " +
               "The JSON MUST have the following strict keys: 'overallHealthScore' (e.g., '82/100'), " +
               "'identifiedAnomalies' (e.g., 'Slightly elevated LDL'), 'nutritionalDeficiencies' (e.g., 'Low Vitamin D'), " +
               "and 'riskFactors' (e.g., 'Low cardiovascular risk').";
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

    private BloodAnalysisResult parseResponse(String responseBody, ReportEvent event) {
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
                    
                    return BloodAnalysisResult.builder()
                            .reportId(event.getId())
                            .userId(event.getUserId())
                            .overallHealthScore(resultNode.path("overallHealthScore").asText("N/A"))
                            .identifiedAnomalies(resultNode.path("identifiedAnomalies").asText("None"))
                            .nutritionalDeficiencies(resultNode.path("nutritionalDeficiencies").asText("None"))
                            .riskFactors(resultNode.path("riskFactors").asText("None"))
                            .analyzedAt(LocalDateTime.now())
                            .build();
                }
            }
        } catch (Exception e) {
            log.error("Failed to parse Gemini response: {}", responseBody, e);
        }
        return createFallbackResult(event);
    }
    
    private BloodAnalysisResult createFallbackResult(ReportEvent event) {
        return BloodAnalysisResult.builder()
                .reportId(event.getId())
                .userId(event.getUserId())
                .overallHealthScore("Fallback/100")
                .identifiedAnomalies("Unable to analyze - AI Service Unavailable")
                .nutritionalDeficiencies("Unable to analyze - AI Service Unavailable")
                .riskFactors("Unable to analyze - AI Service Unavailable")
                .analyzedAt(LocalDateTime.now())
                .build();
    }
}
