package com.smartcanteen.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
@Tag(name = "Health Check", description = "Application and platform health monitoring")
public class HealthController {

    @GetMapping("/health")
    @Operation(summary = "Platform health check endpoint for monitoring & deployment")
    public ResponseEntity<Map<String, Object>> healthCheck() {
        Map<String, Object> status = new HashMap<>();
        status.put("status", "UP");
        status.put("service", "smart-canteen-backend");
        status.put("timestamp", LocalDateTime.now());
        return ResponseEntity.ok(status);
    }
}
