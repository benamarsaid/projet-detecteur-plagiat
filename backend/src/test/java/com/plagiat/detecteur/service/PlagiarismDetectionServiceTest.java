package com.plagiat.detecteur.service;

import com.plagiat.detecteur.dto.PlagiarismMatchDto;
import com.plagiat.detecteur.entity.ReferenceMaterial;
import com.plagiat.detecteur.repository.ReferenceMaterialRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import java.util.Arrays;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PlagiarismDetectionServiceTest {

    @Mock
    private ReferenceMaterialRepository referenceMaterialRepository;

    @InjectMocks
    private PlagiarismDetectionService plagiarismDetectionService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testCalculateSimilarity() {
        String text1 = "This is a test document for plagiarism detection";
        String text2 = "This is a test document for plagiarism detection";
        
        double similarity = plagiarismDetectionService.calculateSimilarity(text1, text2);
        
        // Identical texts should have 100% similarity (1.0 in decimal form)
        assertEquals(1.0, similarity, 0.1, "Identical texts should have high similarity");
    }

    @Test
    void testCalculateSimilarityWithDifferentTexts() {
        String text1 = "This is a test document for plagiarism detection";
        String text2 = "xyz1234567890!@#$%^&*()_+{}|:<>?~";
        
        double similarity = plagiarismDetectionService.calculateSimilarity(text1, text2);
        
        // Completely different texts should have very low similarity
        assertTrue(similarity < 0.1, "Completely different texts should have very low similarity: " + similarity);
    }

    @Test
    void testDetectPlagiarismWithEmptyText() {
        List<PlagiarismMatchDto> result = plagiarismDetectionService.detectPlagiarism("", null);
        
        assertNotNull(result);
        assertTrue(result.isEmpty(), "Should return empty list for empty text");
    }

    @Test
    void testDetectPlagiarismWithNullText() {
        List<PlagiarismMatchDto> result = plagiarismDetectionService.detectPlagiarism(null, null);
        
        assertNotNull(result);
        assertTrue(result.isEmpty(), "Should return empty list for null text");
    }

    @Test
    void testCalculateOverallPlagiarismPercentage() {
        // Test with empty matches
        double percentage = plagiarismDetectionService.calculateOverallPlagiarismPercentage(null, 1000);
        assertEquals(0.0, percentage, "Should return 0 for null matches");
        
        // Test with empty list
        double percentage2 = plagiarismDetectionService.calculateOverallPlagiarismPercentage(List.of(), 1000);
        assertEquals(0.0, percentage2, "Should return 0 for empty matches list");
    }

    @Test
    void testReferenceMaterialEntityCreation() {
        ReferenceMaterial material = new ReferenceMaterial(
            "Test Title",
            "Test Author", 
            "http://example.com",
            "This is test content for reference material"
        );
        
        assertEquals("Test Title", material.getTitle());
        assertEquals("Test Author", material.getAuthor());
        assertEquals("http://example.com", material.getSourceUrl());
        assertNotNull(material.getContent());
        assertTrue(material.getIsActive());
        assertNotNull(material.getCreatedAt());
    }
}