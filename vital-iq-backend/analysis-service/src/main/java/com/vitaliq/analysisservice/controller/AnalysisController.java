package com.vitaliq.analysisservice.controller;

import com.vitaliq.analysisservice.entity.BloodAnalysisResult;
import com.vitaliq.analysisservice.service.AnalysisService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/analyses")
@RequiredArgsConstructor
public class AnalysisController {

    private final AnalysisService analysisService;

    @GetMapping("/user")
    public ResponseEntity<List<BloodAnalysisResult>> getUserAnalyses(
            @RequestHeader(value = "loggedInUser", required = false) String userId
    ) {
        if(userId == null) {
            userId = "test_user_if_missing_jwt";
        }
        return ResponseEntity.ok(analysisService.getUserAnalyses(userId));
    }

    @GetMapping("/report/{reportId}")
    public ResponseEntity<BloodAnalysisResult> getAnalysisByReport(
            @PathVariable String reportId
    ) {
        return ResponseEntity.ok(analysisService.getAnalysisByReportId(reportId));
    }
}
