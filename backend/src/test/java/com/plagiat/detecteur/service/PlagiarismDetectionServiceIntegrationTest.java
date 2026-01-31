package com.plagiat.detecteur.service;

import com.plagiat.detecteur.dto.PlagiarismMatchDto;
import com.plagiat.detecteur.entity.ReferenceMaterial;
import com.plagiat.detecteur.repository.ReferenceMaterialRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class PlagiarismDetectionServiceIntegrationTest {

    @Autowired
    private PlagiarismDetectionService plagiarismDetectionService;

    @Autowired
    private ReferenceMaterialRepository referenceMaterialRepository;

    @BeforeEach
    void setUp() {
        // Clean up existing reference materials
        referenceMaterialRepository.deleteAll();
        
        // Add test reference materials
        ReferenceMaterial ref1 = new ReferenceMaterial();
        ref1.setTitle("مقدمة في علم الحاسوب");
        ref1.setAuthor("د. أحمد محمد");
        ref1.setContent("علم الحاسوب هو مجال يدرس الأنظمة الحاسوبية والحوسبة. يتناول هذا العلم تصميم وتحليل الخوارزميات والهياكل البيانية والبرمجة.");
        ref1.setLanguage("ar");
        ref1.setCategory("academic");
        ref1.setIsActive(true);
        referenceMaterialRepository.save(ref1);

        ReferenceMaterial ref2 = new ReferenceMaterial();
        ref2.setTitle("البرمجة الشيئية");
        ref2.setAuthor("د. فاطمة علي");
        ref2.setContent("البرمجة الشيئية هي نموذج برمجي يعتمد على مفاهيم الكائنات والصفوف والوراثة. تساعد هذه الطريقة في تنظيم الكود وإعادة استخدامه.");
        ref2.setLanguage("ar");
        ref2.setCategory("academic");
        ref2.setIsActive(true);
        referenceMaterialRepository.save(ref2);
    }

    @Test
    void testCalculateSimilarity_IdenticalTexts() {
        String text1 = "This is a test document";
        String text2 = "This is a test document";
        
        double similarity = plagiarismDetectionService.calculateSimilarity(text1, text2);
        
        // Should be very high for identical texts
        assertTrue(similarity > 0.9, "Identical texts should have high similarity score: " + similarity);
        System.out.println("Identical texts similarity: " + similarity);
    }

    @Test
    void testCalculateSimilarity_SimilarTexts() {
        String text1 = "علم الحاسوب هو مجال يدرس الأنظمة الحاسوبية والحوسبة";
        String text2 = "علم الحاسوب هو مجال يهتم بدراسة الأنظمة الحاسوبية";
        
        double similarity = plagiarismDetectionService.calculateSimilarity(text1, text2);
        
        // Should be moderately high for similar texts
        assertTrue(similarity > 0.5, "Similar texts should have moderate similarity score: " + similarity);
        System.out.println("Similar texts similarity: " + similarity);
    }

    @Test
    void testCalculateSimilarity_DifferentTexts() {
        String text1 = "This is about computer science";
        String text2 = "This is about cooking recipes";
        
        double similarity = plagiarismDetectionService.calculateSimilarity(text1, text2);
        
        // Should be low for different texts
        assertTrue(similarity < 0.3, "Different texts should have low similarity score: " + similarity);
        System.out.println("Different texts similarity: " + similarity);
    }

    @Test
    void testDetectPlagiarism_WithDatabaseReferences() {
        String originalText = "علم الحاسوب هو مجال يدرس الأنظمة الحاسوبية والحوسبة. هذا العلم مفيد جداً في حياتنا اليومية.";
        
        // Empty reference texts list to force database usage
        List<String> referenceTexts = Arrays.asList();
        
        List<PlagiarismMatchDto> matches = plagiarismDetectionService.detectPlagiarism(originalText, referenceTexts);
        
        // Should find matches from database
        assertFalse(matches.isEmpty(), "Should find matches from database references");
        System.out.println("Found " + matches.size() + " matches from database");
        
        for (PlagiarismMatchDto match : matches) {
            System.out.println("Match: " + match.getSourceTitle() + " - Similarity: " + match.getSimilarity() + "%");
        }
    }

    @Test
    void testDetectPlagiarism_HighSimilarityThreshold() {
        String originalText = "علم الحاسوب هو مجال يدرس الأنظمة الحاسوبية والحوسبة";
        String referenceText = "علم الحاسوب هو مجال يهتم بدراسة الأنظمة الحاسوبية";
        
        List<String> referenceTexts = Arrays.asList(referenceText);
        
        List<PlagiarismMatchDto> matches = plagiarismDetectionService.detectPlagiarism(originalText, referenceTexts);
        
        // With threshold 0.3, this should find a match
        assertFalse(matches.isEmpty(), "Should find match with similarity above 0.3 threshold");
        System.out.println("High threshold test - Found matches: " + matches.size());
    }

    @Test
    void testTextNormalization() {
        String text1 = "Hello, World! How are you?";
        String text2 = "hello world how are you";
        
        double similarity = plagiarismDetectionService.calculateSimilarity(text1, text2);
        
        // After normalization, these should be very similar
        assertTrue(similarity > 0.8, "Normalized texts should be very similar: " + similarity);
        System.out.println("Normalized text similarity: " + similarity);
    }

    @Test
    void testCalculateOverallPlagiarismPercentage() {
        String originalText = "This is a test document with some content that might be plagiarized from reference materials.";
        
        PlagiarismMatchDto match1 = new PlagiarismMatchDto();
        match1.setStartPosition(10);
        match1.setEndPosition(30);
        match1.setSimilarity(85.0);
        
        PlagiarismMatchDto match2 = new PlagiarismMatchDto();
        match2.setStartPosition(40);
        match2.setEndPosition(60);
        match2.setSimilarity(90.0);
        
        List<PlagiarismMatchDto> matches = Arrays.asList(match1, match2);
        
        double percentage = plagiarismDetectionService.calculateOverallPlagiarismPercentage(matches, originalText.length());
        
        // Should calculate a reasonable percentage
        assertTrue(percentage > 0, "Plagiarism percentage should be greater than 0: " + percentage);
        assertTrue(percentage <= 100, "Plagiarism percentage should not exceed 100: " + percentage);
        System.out.println("Overall plagiarism percentage: " + percentage + "%");
    }
}