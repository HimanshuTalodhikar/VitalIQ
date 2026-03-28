package com.vitaliq.recommendationservice.controller;

import com.vitaliq.recommendationservice.entity.Recommendation;
import com.vitaliq.recommendationservice.service.RecommendationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/recommendations")
@RequiredArgsConstructor
public class RecommendationController {

    private final RecommendationService recommendationService;

    @GetMapping("/user")
    public ResponseEntity<List<Recommendation>> getUserRecommendations(
            @RequestHeader(value = "loggedInUser", required = false) String userId
    ) {
        if (userId == null) {
            userId = "test_user_if_missing_jwt";
        }
        return ResponseEntity.ok(recommendationService.getUserRecommendations(userId));
    }
}
