package com.plagiat.detecteur.service;

import com.plagiat.detecteur.dto.DocumentAnalysisDto;
import com.plagiat.detecteur.dto.PlagiarismMatchDto;
import com.plagiat.detecteur.entity.DocumentAnalysis;
import com.plagiat.detecteur.entity.PlagiarismMatch;
import com.plagiat.detecteur.entity.ReferenceMaterial;
import com.plagiat.detecteur.entity.User;
import com.plagiat.detecteur.repository.DocumentAnalysisRepository;
import com.plagiat.detecteur.repository.PlagiarismMatchRepository;
import com.plagiat.detecteur.repository.ReferenceMaterialRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class DocumentAnalysisService {
    
    private static final Logger logger = LoggerFactory.getLogger(DocumentAnalysisService.class);

    @Autowired
    private DocumentAnalysisRepository documentAnalysisRepository;

    @Autowired
    private PlagiarismMatchRepository plagiarismMatchRepository;

    @Autowired
    private FileUploadService fileUploadService;

    @Autowired
    private PlagiarismDetectionService plagiarismDetectionService;

    @Autowired
    private ReferenceMaterialRepository referenceMaterialRepository;

    public DocumentAnalysisDto analyzeDocument(User user, MultipartFile file) throws IOException {
        logger.info("Starting document analysis for user ID: {} with file: {}", user.getId(), file.getOriginalFilename());
        
        // Extract text from the uploaded file
        String extractedText;
        try {
            logger.info("Starting text extraction from file: {} (size: {} bytes)", file.getOriginalFilename(), file.getSize());
            extractedText = fileUploadService.extractText(file);
            logger.info("Extracted text length: {} characters", extractedText.length());
            
            // Additional diagnostic for extracted text
            logger.debug("Extracted text sample (first 100 chars): {}", 
                        extractedText.substring(0, Math.min(100, extractedText.length())));
            
            // Check for Arabic characters
            long arabicChars = extractedText.codePoints()
                .filter(cp -> cp >= 0x0600 && cp <= 0x06FF)  // Arabic Unicode range
                .count();
            logger.info("Extracted text contains {} Arabic characters", arabicChars);
            
        } catch (IOException e) {
            logger.error("Failed to extract text from uploaded file: {}", file.getOriginalFilename(), e);
            throw new RuntimeException("Could not process the uploaded document: " + e.getMessage(), e);
        } catch (IllegalArgumentException e) {
            logger.error("Invalid file argument: {}", file.getOriginalFilename(), e);
            throw new RuntimeException("Invalid file: " + e.getMessage(), e);
        } catch (Exception e) {
            logger.error("Unexpected error during file extraction: {}", file.getOriginalFilename(), e);
            throw new RuntimeException("Unexpected error during file processing: " + e.getMessage(), e);
        }

        // Create a new document analysis record
        DocumentAnalysis documentAnalysis = new DocumentAnalysis(
                user,
                file.getOriginalFilename(),
                getFileExtension(file.getOriginalFilename()),
                file.getSize(),
                extractedText
        );

        // Save the analysis record first
        logger.debug("Saving document analysis to database");
        try {
            documentAnalysis = documentAnalysisRepository.save(documentAnalysis);
            logger.debug("Document analysis saved with ID: {}", documentAnalysis.getId());
        } catch (Exception e) {
            logger.error("Database error occurred while saving document analysis", e);
            throw new RuntimeException("Failed to save document analysis: " + e.getMessage(), e);
        }

        // Get reference texts from database
        List<String> referenceTexts = getReferenceTextsFromDatabase();
        
        // Diagnostic: Log what we got from the database
        logger.info("Reference texts loaded from database: {} items", referenceTexts.size());
        if (!referenceTexts.isEmpty()) {
            logger.info("First reference text sample (first 100 chars): {}", 
                referenceTexts.get(0).substring(0, Math.min(100, referenceTexts.get(0).length())));
        }

        // Detect plagiarism
        List<PlagiarismMatchDto> matches;
        try {
            matches = plagiarismDetectionService.detectPlagiarism(extractedText, referenceTexts);
        } catch (Exception e) {
            logger.error("Error occurred during plagiarism detection", e);
            matches = new java.util.ArrayList<>(); // Return empty list if detection fails
        }

        // Calculate overall plagiarism percentage
        logger.info("Found {} matches in extracted text of {} characters", matches.size(), extractedText != null ? extractedText.length() : 0);
        
        // Diagnostic logging for percentage calculation
        int textLength = extractedText != null ? extractedText.length() : 0;
        logger.info("Calling calculateOverallPlagiarismPercentage with {} matches and text length {}", matches.size(), textLength);
        
        double plagiarismPercentage = plagiarismDetectionService.calculateOverallPlagiarismPercentage(matches, textLength);
        logger.info("Calculated plagiarism percentage: {:.2f}%", plagiarismPercentage);

        // Save plagiarism matches
        try {
            for (PlagiarismMatchDto matchDto : matches) {
                PlagiarismMatch plagiarismMatch = new PlagiarismMatch();
                plagiarismMatch.setDocumentAnalysis(documentAnalysis);
                plagiarismMatch.setSourceUrl(matchDto.getSourceUrl());
                plagiarismMatch.setSourceTitle(matchDto.getSourceTitle());
                plagiarismMatch.setMatchedText(matchDto.getMatchedText());
                plagiarismMatch.setOriginalText(matchDto.getOriginalText());
                plagiarismMatch.setSimilarity(matchDto.getSimilarity());
                plagiarismMatch.setStartPosition(matchDto.getStartPosition());
                plagiarismMatch.setEndPosition(matchDto.getEndPosition());

                plagiarismMatchRepository.save(plagiarismMatch);
            }
        } catch (Exception e) {
            logger.error("Database error occurred while saving plagiarism matches", e);
            throw new RuntimeException("Failed to save plagiarism matches: " + e.getMessage(), e);
        }

        // Update the analysis result with plagiarism percentage
        documentAnalysis.setPlagiarismPercentage(plagiarismPercentage);
        documentAnalysis.setAnalysisResult(createAnalysisReport(matches, plagiarismPercentage));
        try {
            documentAnalysis = documentAnalysisRepository.save(documentAnalysis);
        } catch (Exception e) {
            logger.error("Database error occurred while updating document analysis with results", e);
            throw new RuntimeException("Failed to update document analysis: " + e.getMessage(), e);
        }

        // Convert to DTO and return
        return convertToDto(documentAnalysis, matches);
    }

    public List<DocumentAnalysisDto> getUserAnalyses(User user) {
        List<DocumentAnalysis> analyses = documentAnalysisRepository.findByUserOrderByCreatedAtDesc(user);
        return analyses.stream()
                .map(this::convertToDtoWithMatches)
                .collect(Collectors.toList());
    }

    public DocumentAnalysisDto getAnalysisById(Long id) {
        DocumentAnalysis analysis = documentAnalysisRepository.findById(id).orElse(null);
        if (analysis == null) {
            return null;
        }

        // Get associated plagiarism matches
        List<PlagiarismMatch> matches = plagiarismMatchRepository.findByDocumentAnalysisId(id);
        List<PlagiarismMatchDto> matchDtos = matches.stream()
                .map(this::convertMatchToDto)
                .collect(Collectors.toList());

        return convertToDto(analysis, matchDtos);
    }

    private List<String> getReferenceTextsFromDatabase() {
        logger.info("=== DATABASE REFERENCE MATERIALS LOADING ===");
        
        // Get reference materials from database with enhanced error handling
        List<String> referenceTexts = new ArrayList<>();
        
        try {
            // Use the enhanced repository method for better performance
            List<com.plagiat.detecteur.entity.ReferenceMaterial> referenceMaterials = 
                referenceMaterialRepository.findAllActiveOrderedByNewest();
            
            logger.info("Successfully retrieved {} active reference materials from database", referenceMaterials.size());
            
            // Log database statistics
            long totalMaterials = referenceMaterialRepository.countActiveMaterials();
            long arabicMaterials = referenceMaterialRepository.countActiveByLanguage("ar");
            long englishMaterials = referenceMaterialRepository.countActiveByLanguage("en");
            Double avgWordCount = referenceMaterialRepository.getAverageWordCount();
            
            logger.debug("Database statistics: Total={}, Arabic={}, English={}, Avg words={}", 
                        totalMaterials, arabicMaterials, englishMaterials, 
                        avgWordCount != null ? String.format("%.1f", avgWordCount) : "N/A");
            
            // Filter and extract valid content
            int validMaterials = 0;
            int emptyMaterials = 0;
            int shortMaterials = 0;
            
            for (com.plagiat.detecteur.entity.ReferenceMaterial material : referenceMaterials) {
                // Enhanced diagnostic for content retrieval
                logger.debug("Processing reference material ID={}, Title='{}', Content is null: {}, Content length: {}", 
                             material.getId(), material.getTitle(), 
                             material.getContent() == null, 
                             material.getContent() != null ? material.getContent().length() : 0);
                
                if (material.getContent() == null || material.getContent().trim().isEmpty()) {
                    emptyMaterials++;
                    logger.debug("Skipping empty reference material: ID={}, Title='{}'", 
                                material.getId(), material.getTitle());
                    continue;
                }
                
                // Filter out very short materials (less than 20 words)
                String content = material.getContent().trim();
                int wordCount = content.split("\\s+").length;
                if (wordCount < 20) {
                    shortMaterials++;
                    logger.debug("Skipping short reference material: ID={}, Words={}, Title='{}'", 
                                material.getId(), wordCount, material.getTitle());
                    continue;
                }
                
                referenceTexts.add(content);
                validMaterials++;
                
                // Log first few materials for verification
                if (validMaterials <= 3) {
                    logger.debug("Loaded reference material {}: ID={}, Title='{}', Words={}, Lang={}", 
                                validMaterials, material.getId(), material.getTitle(), wordCount, material.getLanguage());
                    logger.debug("  Content sample (first 100 chars): {}", 
                                content.substring(0, Math.min(100, content.length())));
                }
            }
            
            logger.info("Reference materials processing complete: {} valid, {} empty, {} short", 
                       validMaterials, emptyMaterials, shortMaterials);
            logger.info("Final reference texts count: {}", referenceTexts.size());
            
        } catch (Exception e) {
            logger.error("CRITICAL ERROR: Failed to load reference materials from database", e);
            logger.error("Technical details: {}", e.getMessage());
            logger.error("Stack trace: ", e);
            
            // Fallback to minimal hardcoded references if database fails
            logger.warn("=== FALLBACK TO HARDCODED REFERENCES ===");
            referenceTexts = getFallbackReferenceTexts();
            logger.warn("Loaded {} fallback reference texts", referenceTexts.size());
            
            // Log the actual fallback references for debugging
            for (int i = 0; i < referenceTexts.size(); i++) {
                logger.debug("Fallback reference {}: {}", i, referenceTexts.get(i).substring(0, Math.min(50, referenceTexts.get(i).length())));
            }
        }
        
        return referenceTexts;
    }
    
    private List<String> getFallbackReferenceTexts() {
        // Minimal fallback references for testing
        List<String> references = new ArrayList<>();
        references.add("علم الحاسوب هو مجال يدرس الأنظمة الحاسوبية والحوسبة");
        references.add("البرمجة الشيئية هي نموذج برمجي يعتمد على مفاهيم الكائنات");
        references.add("قواعد البيانات العلائقية تنظم البيانات في جداول مرتبطة");
        references.add("أمن المعلومات يحمي البيانات من الوصول غير المصرح به");
        references.add("الذكاء الاصطناعي هو مجال يهدف إلى تطوير أنظمة قادرة على التفكير");
        return references;
    }

    private String getFileExtension(String fileName) {
        if (fileName == null || fileName.lastIndexOf('.') == -1) {
            return "";
        }
        return fileName.substring(fileName.lastIndexOf('.') + 1).toLowerCase();
    }

    private String createAnalysisReport(List<PlagiarismMatchDto> matches, double plagiarismPercentage) {
        StringBuilder report = new StringBuilder();
        report.append("Plagiarism Analysis Report\n");
        report.append("========================\n");
        report.append("Total Plagiarism Percentage: ").append(String.format("%.2f", plagiarismPercentage)).append("%\n");
        report.append("Number of matches found: ").append(matches.size()).append("\n\n");

        if (!matches.isEmpty()) {
            report.append("Detailed Matches:\n");
            report.append("-----------------\n");
            for (int i = 0; i < matches.size(); i++) {
                PlagiarismMatchDto match = matches.get(i);
                report.append("Match ").append(i + 1).append(":\n");
                report.append("  Source: ").append(match.getSourceTitle()).append("\n");
                report.append("  Similarity: ").append(String.format("%.2f", match.getSimilarity())).append("%\n");
                report.append("  Snippet: ").append(match.getMatchedText().length() > 100 ? 
                        match.getMatchedText().substring(0, 100) + "..." : match.getMatchedText()).append("\n\n");
            }
        } else {
            report.append("No significant matches found. The document appears to be original.\n");
        }

        return report.toString();
    }

    private DocumentAnalysisDto convertToDto(DocumentAnalysis analysis, List<PlagiarismMatchDto> matches) {
        DocumentAnalysisDto dto = new DocumentAnalysisDto(
                analysis.getId(),
                analysis.getUser().getId(),
                analysis.getDocumentName(),
                analysis.getDocumentType(),
                analysis.getDocumentSize(),
                analysis.getContent(),
                analysis.getAnalysisResult(),
                analysis.getPlagiarismPercentage(),
                analysis.getCreatedAt()
        );
        dto.setPlagiarismMatches(matches);
        return dto;
    }

    private DocumentAnalysisDto convertToDtoWithMatches(DocumentAnalysis analysis) {
        List<PlagiarismMatch> matches = plagiarismMatchRepository.findByDocumentAnalysisId(analysis.getId());
        List<PlagiarismMatchDto> matchDtos = matches.stream()
                .map(this::convertMatchToDto)
                .collect(Collectors.toList());
        return convertToDto(analysis, matchDtos);
    }

    private PlagiarismMatchDto convertMatchToDto(PlagiarismMatch match) {
        return new PlagiarismMatchDto(
                match.getId(),
                match.getSourceUrl(),
                match.getSourceTitle(),
                match.getMatchedText(),
                match.getOriginalText(),
                match.getSimilarity(),
                match.getStartPosition(),
                match.getEndPosition()
        );
    }
}