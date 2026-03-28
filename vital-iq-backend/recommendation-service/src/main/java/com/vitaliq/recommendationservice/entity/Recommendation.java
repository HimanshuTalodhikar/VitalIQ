package com.vitaliq.recommendationservice.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
public class Recommendation implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String userId;
    private String analysisId;

    @Column(columnDefinition = "TEXT")
    private String dietPlan;

    @Column(columnDefinition = "TEXT")
    private String workoutPlan;

    @Column(columnDefinition = "TEXT")
    private String lifestyleChanges;

    private LocalDateTime createdAt;
}
