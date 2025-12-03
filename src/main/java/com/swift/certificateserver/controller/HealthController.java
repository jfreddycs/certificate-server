package com.swift.certificateserver.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "Health", description = "Health check endpoints")
public class HealthController {

    @GetMapping("/health")
    @Operation(summary = "Public health check endpoint")
    public ResponseEntity<Map<String, Object>> health() {
        Map<String, Object> health = new HashMap<>();
        health.put("status", "UP");
        health.put("service", "Certificate Server");
        health.put("timestamp", LocalDateTime.now());
        health.put("version", "1.0.0");
        return ResponseEntity.ok(health);
    }

    @GetMapping("/secure/health")
    @PreAuthorize("hasRole('CLIENT')")
    @Operation(summary = "Secure health check endpoint")
    public ResponseEntity<Map<String, Object>> secureHealth(Authentication authentication) {
        Map<String, Object> health = new HashMap<>();
        health.put("status", "UP");
        health.put("service", "Certificate Server - Secure");
        health.put("timestamp", LocalDateTime.now());
        health.put("authenticated", true);
        health.put("client", authentication.getName());
        health.put("authorities", authentication.getAuthorities());
        return ResponseEntity.ok(health);
    }
}