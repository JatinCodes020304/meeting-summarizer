package com.meetingsummarizer.backend.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Verifies the server is up. Once running locally, visit:
 *   http://localhost:8080/api/health
 * in a browser or Postman — a 200 response with {"status":"ok"}
 * confirms Spring Boot booted correctly and is reachable.
 */
@RestController
public class HealthController {

    @GetMapping("/api/health")
    public Map<String, String> health() {
        return Map.of("status", "ok");
    }

}
