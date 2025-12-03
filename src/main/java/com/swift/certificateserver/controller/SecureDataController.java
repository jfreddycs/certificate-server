package com.swift.certificateserver.controller;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/data")
@Validated
@Tag(name = "Secure Data", description = "Secure data operations with mTLS")
@SecurityRequirement(name = "client-certificate")
public class SecureDataController {

    private static final Logger logger = LoggerFactory.getLogger(SecureDataController.class);

    @GetMapping("/secure")
    @PreAuthorize("hasRole('CLIENT')")
    @CircuitBreaker(name = "apiService", fallbackMethod = "fallbackGetData")
    @Operation(summary = "Get secure data", description = "Retrieve secure data using client certificate authentication")
    public ResponseEntity<Map<String, Object>> getSecureData(
            Authentication authentication,
            @Parameter(description = "Data type filter")
            @RequestParam(required = false) String type) {

        logger.info("Secure data request from client: {}", authentication.getName());

        Map<String, Object> data = new HashMap<>();
        data.put("id", UUID.randomUUID().toString());
        data.put("name", "Secure Confidential Data");
        data.put("type", type != null ? type : "default");
        data.put("createdAt", LocalDateTime.now());
        data.put("securityLevel", "HIGH");
        data.put("owner", authentication.getName());
        data.put("message", "This data is protected by mutual TLS authentication");

        Map<String, Object> response = new HashMap<>();
        response.put("status", "success");
        response.put("timestamp", LocalDateTime.now());
        response.put("data", data);
        response.put("clientInfo", Map.of(
                "clientId", authentication.getName(),
                "authorities", authentication.getAuthorities()
        ));

        return ResponseEntity.ok(response);
    }

    @PostMapping("/submit")
    @PreAuthorize("hasRole('CLIENT')")
    @Operation(summary = "Submit data", description = "Submit data securely using client certificate")
    public ResponseEntity<Map<String, Object>> submitData(
            Authentication authentication,
            @Valid @RequestBody DataRequest request) {

        logger.info("Data submission from client: {}", authentication.getName());

        // Process the data
        String processedId = "PROC-" + UUID.randomUUID().toString();

        Map<String, Object> response = new HashMap<>();
        response.put("status", "success");
        response.put("message", "Data processed successfully");
        response.put("timestamp", LocalDateTime.now());
        response.put("processedId", processedId);
        response.put("client", authentication.getName());
        response.put("originalData", request);
        response.put("processedAt", LocalDateTime.now());

        return ResponseEntity.ok(response);
    }

    @GetMapping("/admin/reports")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Admin reports", description = "Admin-only reports endpoint")
    public ResponseEntity<Map<String, Object>> getAdminReports(Authentication authentication) {
        Map<String, Object> report = new HashMap<>();
        report.put("reportId", UUID.randomUUID().toString());
        report.put("type", "ADMIN_REPORT");
        report.put("generatedBy", authentication.getName());
        report.put("timestamp", LocalDateTime.now());
        report.put("content", "This is sensitive admin report data");

        return ResponseEntity.ok(report);
    }

    public ResponseEntity<Map<String, Object>> fallbackGetData(
            Authentication authentication,
            String type,
            Exception e) {

        logger.warn("Fallback triggered for getSecureData", e);

        Map<String, Object> fallback = new HashMap<>();
        fallback.put("status", "degraded");
        fallback.put("message", "Service experiencing high load, please try again later");
        fallback.put("timestamp", LocalDateTime.now());
        fallback.put("fallback", true);

        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(fallback);
    }

    // Request DTOs
    public static class DataRequest {
        @NotBlank(message = "Payload is required")
        private String payload;

        private String metadata;

        // Getters and setters
        public String getPayload() { return payload; }
        public void setPayload(String payload) { this.payload = payload; }
        public String getMetadata() { return metadata; }
        public void setMetadata(String metadata) { this.metadata = metadata; }
    }
}