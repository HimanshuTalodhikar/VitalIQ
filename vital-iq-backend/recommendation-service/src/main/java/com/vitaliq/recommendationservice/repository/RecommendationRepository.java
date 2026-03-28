package com.vitaliq.recommendationservice.repository;

import com.vitaliq.recommendationservice.entity.Recommendation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RecommendationRepository extends JpaRepository<Recommendation, Long> {
    List<Recommendation> findByUserId(String userId);
    Optional<Recommendation> findByAnalysisId(String analysisId);
}
