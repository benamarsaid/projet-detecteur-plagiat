package com.plagiat.detecteur.controller;

import com.plagiat.detecteur.dto.DocumentAnalysisDto;
import com.plagiat.detecteur.entity.User;
import com.plagiat.detecteur.repository.UserRepository;
import com.plagiat.detecteur.service.DocumentAnalysisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/analyses")
@CrossOrigin(origins = "*")
public class DocumentAnalysisController {

    private static final org.slf4j.Logger logger = org.slf4j.LoggerFactory.getLogger(DocumentAnalysisController.class);

    @Autowired
    private DocumentAnalysisService documentAnalysisService;
    
    @Autowired
    private UserRepository userRepository;

    @PostMapping("/analyze")
    public ResponseEntity<DocumentAnalysisDto> analyzeDocument(
            @RequestParam("file") MultipartFile file,
            @RequestParam("userId") Long userId) {
        
        // Validate file is not null
        if (file == null || file.isEmpty()) {
            logger.warn("Received empty or null file for analysis");
            return ResponseEntity.badRequest().build();
        }
        
        // Validate user ID is positive
        logger.info("Received userId parameter: {}", userId);
        if (userId == null || userId <= 0) {
            logger.warn("Invalid user ID provided: {}", userId);
            return ResponseEntity.badRequest().build();
        }
        
        // Log file information for debugging
        logger.debug("Processing file upload: {} with size: {} bytes", file.getOriginalFilename(), file.getSize());
        
        // Validate that the user exists in the database
        User user;
        try {
            user = userRepository.findById(userId).orElse(null);
        } catch (Exception e) {
            logger.error("Database error occurred while fetching user with ID: {}", userId, e);
            return ResponseEntity.status(500).body(null);
        }
        
        if (user == null) {
            logger.warn("User not found with ID: {}", userId);
            return ResponseEntity.status(404).build(); // User not found
        }
        
        try {
            DocumentAnalysisDto result = documentAnalysisService.analyzeDocument(user, file);
            // Controller-Level Logging: Before returning the response, print the final object to the console
            logger.info("Final JSON to be sent: {}", result);
            System.out.println("Final JSON to be sent: " + result);
            return ResponseEntity.ok(result);
        } catch (IllegalArgumentException e) {
            logger.error("Invalid argument error during document analysis: {}", e.getMessage());
            return ResponseEntity.badRequest().body(null);
        } catch (RuntimeException e) {
            logger.error("Runtime error during document analysis: {}", e.getMessage(), e);
            return ResponseEntity.unprocessableEntity().build();
        } catch (Exception e) {
            logger.error("Unexpected error during document analysis: {}", e.getMessage(), e);
            e.printStackTrace();
            return ResponseEntity.status(500).body(null);
        }
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<DocumentAnalysisDto>> getUserAnalyses(@PathVariable Long userId) {
        // In a real application, you'd get the user from the authenticated session
        User user = new User();
        user.setId(userId);
        
        List<DocumentAnalysisDto> analyses = documentAnalysisService.getUserAnalyses(user);
        return ResponseEntity.ok(analyses);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DocumentAnalysisDto> getAnalysisById(@PathVariable Long id) {
        DocumentAnalysisDto analysis = documentAnalysisService.getAnalysisById(id);
        if (analysis != null) {
            return ResponseEntity.ok(analysis);
        } else {
            return ResponseEntity.notFound().build();
        }
    }
}