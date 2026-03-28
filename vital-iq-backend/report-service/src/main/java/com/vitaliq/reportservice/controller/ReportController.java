package com.vitaliq.reportservice.controller;

import com.vitaliq.reportservice.entity.ReportMetadata;
import com.vitaliq.reportservice.service.ReportServiceLogic;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/v1/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportServiceLogic reportServiceLogic;

    @PostMapping("/upload")
    public ResponseEntity<ReportMetadata> uploadReport(
            @RequestParam("file") MultipartFile file,
            @RequestHeader(value = "loggedInUser", required = false) String userId
    ) {
        // userId should ideally come from Gateway after JWT validation
        if(userId == null) {
            userId = "anonymous_or_extract_from_token_manually";
        }
        return ResponseEntity.ok(reportServiceLogic.handleUpload(file, userId));
    }

    @GetMapping("/user")
    public ResponseEntity<List<ReportMetadata>> getUserReports(
            @RequestHeader(value = "loggedInUser", required = false) String userId
    ) {
        if(userId == null) {
            userId = "anonymous_or_extract_from_token_manually";
        }
        return ResponseEntity.ok(reportServiceLogic.getUserReports(userId));
    }
}
