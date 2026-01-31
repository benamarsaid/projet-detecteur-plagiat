package com.plagiat.detecteur.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class MainController {

    @GetMapping("/health")
    public Map<String, Object> healthCheck() {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "UP");
        response.put("service", "Plagiarism Detection API");
        response.put("version", "1.0.0");
        response.put("timestamp", System.currentTimeMillis());
        return response;
    }

    @GetMapping("/info")
    public Map<String, Object> getInfo() {
        Map<String, Object> response = new HashMap<>();
        response.put("name", "Plagiarism Detection Service");
        response.put("version", "1.0.0");
        response.put("description", "API for detecting plagiarism in documents");
        response.put("endpoints", Map.of(
            "/api/auth/register", "Register new user",
            "/api/auth/login", "Authenticate user",
            "/api/analyses/analyze", "Analyze document for plagiarism",
            "/api/analyses/user/{userId}", "Get user's analysis history",
            "/api/analyses/{id}", "Get specific analysis by ID"
        ));
        return response;
    }
}