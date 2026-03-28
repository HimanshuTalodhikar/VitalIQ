package com.vitaliq.recommendationservice.service;

import com.vitaliq.recommendationservice.dto.AnalysisEvent;
import com.vitaliq.recommendationservice.entity.Recommendation;
import com.vitaliq.recommendationservice.client.GeminiClient;
import com.vitaliq.recommendationservice.repository.RecommendationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class RecommendationService {

    private final RecommendationRepository repository;
    private final GeminiClient geminiClient;

    @CachePut(value = "recommendations", key = "#p0.userId")
    public Recommendation generateRecommendation(AnalysisEvent event) {
        log.info("Generating recommendation via Gemini AI for user: {}", event.getUserId());

        Recommendation rec = geminiClient.generateRecommendations(event);
        
        return repository.save(rec);
    }

    @Cacheable(value = "recommendations", key = "#p0")
    public List<Recommendation> getUserRecommendations(String userId) {
        log.info("Fetching recommendations for user {} from DB (Cache Miss)", userId);
        return repository.findByUserId(userId);
    }


}
