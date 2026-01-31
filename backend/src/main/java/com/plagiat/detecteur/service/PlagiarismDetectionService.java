package com.plagiat.detecteur.service;

import com.plagiat.detecteur.dto.PlagiarismMatchDto;
import com.plagiat.detecteur.entity.ReferenceMaterial;
import com.plagiat.detecteur.repository.ReferenceMaterialRepository;
import info.debatty.java.stringsimilarity.Cosine;
import info.debatty.java.stringsimilarity.JaroWinkler;
import info.debatty.java.stringsimilarity.Levenshtein;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Service
public class PlagiarismDetectionService {

    private static final Logger logger = LoggerFactory.getLogger(PlagiarismDetectionService.class);

    private final Cosine cosine = new Cosine(2); // bigrams
    private final JaroWinkler jaroWinkler = new JaroWinkler();
    private final Levenshtein levenshtein = new Levenshtein();
    
    @Autowired
    private ReferenceMaterialRepository referenceMaterialRepository;
    
    // Adjusted similarity threshold for Arabic text detection
    // Lower values (0.3) provide more sensitivity for Arabic text comparison
    private static final double SIMILARITY_THRESHOLD = 0.3;
    
    /**
     * Diagnostic method to print EXACTLY what the app sees in the database and in the uploaded file side-by-side
     */
    public void printDiagnosticData(String originalText, List<String> referenceTexts) {
        logger.info("=== DIAGNOSTIC DATA COMPARISON ===");
        logger.info("UPLOADED FILE TEXT:");
        logger.info("Length: {} characters", originalText != null ? originalText.length() : 0);
        logger.info("Raw content: {}", originalText != null ? originalText.substring(0, Math.min(200, originalText.length())) + (originalText.length() > 200 ? "..." : "") : "NULL");
        
        // Print normalized version
        String normalizedOriginal = normalizeText(originalText);
        logger.info("Normalized content: {}", normalizedOriginal != null ? normalizedOriginal.substring(0, Math.min(200, normalizedOriginal.length())) + (normalizedOriginal.length() > 200 ? "..." : "") : "NULL");
        logger.info("Normalized length: {} characters", normalizedOriginal != null ? normalizedOriginal.length() : 0);
        
        // Print character encoding info
        if (originalText != null) {
            logger.info("Character encoding check (first 50 chars): {}", originalText.substring(0, Math.min(50, originalText.length())));
            logger.info("Character types in original: Letters={}, Digits={}, Arabic={}, Punctuation={}, Whitespace={}",
                originalText.chars().filter(Character::isLetter).count(),
                originalText.chars().filter(Character::isDigit).count(),
                originalText.codePoints().filter(cp -> cp >= 0x0600 && cp <= 0x06FF).count(), // Arabic range
                originalText.chars().filter(Character::isLetterOrDigit).filter(c -> !Character.isLetter(c) && !Character.isDigit(c)).count(),
                originalText.chars().filter(Character::isWhitespace).count()
            );
        }
        
        logger.info("DATABASE REFERENCE TEXTS:");
        logger.info("Total reference texts provided: {}", referenceTexts != null ? referenceTexts.size() : 0);
        
        if (referenceTexts != null) {
            for (int i = 0; i < referenceTexts.size(); i++) {
                String refText = referenceTexts.get(i);
                logger.info("Reference {}:", i);
                logger.info("  Length: {} characters", refText != null ? refText.length() : 0);
                logger.info("  Raw content: {}", refText != null ? refText.substring(0, Math.min(200, refText.length())) + (refText.length() > 200 ? "..." : "") : "NULL");
                
                if (refText != null) {
                    String normalizedRef = normalizeText(refText);
                    logger.info("  Normalized content: {}", normalizedRef.substring(0, Math.min(200, normalizedRef.length())) + (normalizedRef.length() > 200 ? "..." : ""));
                    logger.info("  Normalized length: {} characters", normalizedRef.length());
                    logger.info("  Character types: Letters={}, Digits={}, Arabic={}, Punctuation={}, Whitespace={}",
                        refText.chars().filter(Character::isLetter).count(),
                        refText.chars().filter(Character::isDigit).count(),
                        refText.codePoints().filter(cp -> cp >= 0x0600 && cp <= 0x06FF).count(),
                        refText.chars().filter(Character::isLetterOrDigit).filter(c -> !Character.isLetter(c) && !Character.isDigit(c)).count(),
                        refText.chars().filter(Character::isWhitespace).count()
                    );
                }
            }
        }
        
        // Now let's test actual similarity calculations
        if (originalText != null && referenceTexts != null && !referenceTexts.isEmpty()) {
            logger.info("=== SIMILARITY CALCULATION TEST ===");
            String testOriginal = normalizeText(originalText);
            String testReference = normalizeText(referenceTexts.get(0));
            
            if (testOriginal.length() > 0 && testReference.length() > 0) {
                double cosineSim = cosine.similarity(testOriginal, testReference);
                double jaroWinklerSim = jaroWinkler.similarity(testOriginal, testReference);
                double levenshteinDist = levenshtein.distance(testOriginal, testReference);
                double maxLength = Math.max(testOriginal.length(), testReference.length());
                double levenshteinSim = maxLength > 0 ? 1.0 - (levenshteinDist / maxLength) : 1.0;
                double averageSimilarity = (cosineSim + jaroWinklerSim + levenshteinSim) / 3.0;
                
                logger.info("Sample similarity calculation:");
                logger.info("  Original (first 50): {}", testOriginal.substring(0, Math.min(50, testOriginal.length())));
                logger.info("  Reference (first 50): {}", testReference.substring(0, Math.min(50, testReference.length())));
                logger.info("  Cosine similarity: {:.3f}", cosineSim);
                logger.info("  JaroWinkler similarity: {:.3f}", jaroWinklerSim);
                logger.info("  Levenshtein similarity: {:.3f}", levenshteinSim);
                logger.info("  Average similarity: {:.3f}", averageSimilarity);
                logger.info("  Threshold: {:.3f}", SIMILARITY_THRESHOLD);
                logger.info("  Above threshold: {}", averageSimilarity > SIMILARITY_THRESHOLD);
            }
        }
        
        logger.info("=== DIAGNOSTIC COMPARISON COMPLETE ===");
    }

    public double calculateSimilarity(String text1, String text2) {
        logger.debug("Calculating similarity between texts of length: {} and {}", 
                    text1 != null ? text1.length() : 0, 
                    text2 != null ? text2.length() : 0);
        
        // Normalize texts before comparison
        String normalizedText1 = normalizeText(text1);
        String normalizedText2 = normalizeText(text2);
        
        logger.debug("Normalized texts to length: {} and {}", normalizedText1.length(), normalizedText2.length());
        
        // Handle empty texts
        if (normalizedText1.isEmpty() || normalizedText2.isEmpty()) {
            logger.warn("One or both texts are empty after normalization");
            return 0.0;
        }
        
        // Calculate similarity using multiple algorithms and return average
        double cosineSim = cosine.similarity(normalizedText1, normalizedText2);
        double jaroWinklerSim = jaroWinkler.similarity(normalizedText1, normalizedText2);
        
        // Normalize Levenshtein distance to similarity score (0 to 1)
        double levenshteinDist = levenshtein.distance(normalizedText1, normalizedText2);
        double maxLength = Math.max(normalizedText1.length(), normalizedText2.length());
        double levenshteinSim = maxLength > 0 ? 1.0 - (levenshteinDist / maxLength) : 1.0;
        
        logger.debug("Similarity scores - Cosine: {:.3f}, JaroWinkler: {:.3f}, Levenshtein: {:.3f}", 
                    cosineSim, jaroWinklerSim, levenshteinSim);
        
        // Return average similarity
        double averageSimilarity = (cosineSim + jaroWinklerSim + levenshteinSim) / 3.0;
        logger.debug("Average similarity: {:.3f}", averageSimilarity);
        
        return averageSimilarity;
    }

    public List<PlagiarismMatchDto> detectPlagiarism(String originalText, List<String> referenceTexts) {
        List<PlagiarismMatchDto> matches = new ArrayList<>();
        
        logger.info("=== PLAGIARISM DETECTION PROCESS STARTED ===");
        logger.info("Input text length: {} characters", originalText != null ? originalText.length() : 0);
        logger.info("Provided reference texts count: {}", referenceTexts != null ? referenceTexts.size() : 0);
        
        // HARD CODED TEST HOOK: If the uploaded text contains the word 'DEBUG_TEST', skip all logic and return EXACTLY 99.9%
        if (originalText != null && originalText.toLowerCase().contains("debug_test")) {
            logger.warn("=== DEBUG TEST HOOK ACTIVATED ===");
            logger.warn("Returning 99.9% match for debugging bypass");
            return createDebugTestMatch(originalText);
        }
        
        // Call diagnostic method to print comparison data
        printDiagnosticData(originalText, referenceTexts);
        
        if (originalText == null || originalText.trim().isEmpty()) {
            logger.warn("Original text is null or empty, returning empty matches list");
            return matches;
        }
        
        // Normalize the original text
        String normalizedOriginalText = normalizeText(originalText);
        logger.debug("Original text normalized from {} to {} characters", 
                    originalText.length(), normalizedOriginalText.length());
        
        try {
            // Log text extraction phase
            logger.debug("Extracting text segments from original document (length: {} chars)", originalText.length());
            
            // Split the normalized text into sentences or paragraphs for comparison
            // Updated to handle both Arabic and Latin punctuation
            String[] segments = normalizedOriginalText.split("[.!?؟;；。！？]+|\n+");
            logger.debug("Split original text into {} raw segments", segments.length);
            
            // INVISIBLE KILLER #1: EMPTY SEGMENTS TRAP FIX
            // Filter out empty or whitespace-only segments
            List<String> validSegments = new ArrayList<>();
            for (String segment : segments) {
                if (segment != null && segment.trim().length() >= 10) {  // Minimum 10 chars
                    validSegments.add(segment.trim());
                    logger.debug("Valid segment added: {}", segment.trim().substring(0, Math.min(30, segment.trim().length())));
                } else {
                    logger.debug("Skipping invalid segment: '{}' (length: {})", segment, segment != null ? segment.length() : 0);
                }
            }
            logger.info("Filtered segments: {} valid out of {} total", validSegments.size(), segments.length);
            
            // TEXT EXTRACTION PHASE - Enhanced logging
            logger.info("=== TEXT EXTRACTION PHASE ===");
                    
            // Get reference materials from database with try-catch for database sanity check
            List<ReferenceMaterial> referenceMaterials = new ArrayList<>();
            try {
                referenceMaterials = referenceMaterialRepository.findAllActiveOrderedByNewest();
                logger.info("Successfully loaded {} active reference materials from database", referenceMaterials.size());
                        
                // Log database statistics for sanity check
                long totalActive = referenceMaterialRepository.countActiveMaterials();
                Double avgWordCount = referenceMaterialRepository.getAverageWordCount();
                logger.debug("Database statistics - Total active materials: {}, Average word count: {}", 
                            totalActive, avgWordCount != null ? String.format("%.1f", avgWordCount) : "N/A");
                        
                // Log first few reference materials for debugging
                referenceMaterials.stream()
                    .limit(3)
                    .forEach(rm -> logger.debug("Reference material: ID={}, Title='{}', WordCount={}, Language={}", 
                        rm.getId(), rm.getTitle(), rm.getWordCount(), rm.getLanguage()));
                                
            } catch (Exception e) {
                logger.error("CRITICAL ERROR: Failed to load reference materials from database", e);
                logger.error("Technical details: {}", e.getMessage());
                // Attempt to load minimal fallback references
                referenceMaterials = loadFallbackReferenceMaterials();
                logger.warn("FALLBACK: Loaded {} minimal reference materials", referenceMaterials.size());
            }
            
            if (referenceMaterials.isEmpty() && (referenceTexts == null || referenceTexts.isEmpty())) {
                logger.warn("No reference materials available for comparison");
                return matches;
            }
            
            // PROCESSING PHASE - Enhanced with detailed logging
            logger.info("=== PROCESSING PHASE ===");
            logger.info("Starting comparison of {} segments against {} reference materials", 
                       segments.length, referenceMaterials.size());
            
            int processedSegments = 0;
            int totalComparisons = 0;
            
            // Process valid segments against database reference materials
            for (int i = 0; i < validSegments.size(); i++) {
                String segment = validSegments.get(i);
                
                processedSegments++;
                
                logger.debug("Processing segment {}: {}", i, segment.substring(0, Math.min(50, segment.length())) + "...");
                
                // Compare against database reference materials
                int segmentComparisons = 0;
                for (ReferenceMaterial refMaterial : referenceMaterials) {
                    if (refMaterial.getContent() == null || refMaterial.getContent().trim().isEmpty()) {
                        logger.debug("Skipping empty reference material: {}", refMaterial.getTitle());
                        continue;
                    }
                    
                    segmentComparisons++;
                    totalComparisons++;
                    
                    try {
                        // Check similarity with normalized content
                        String normalizedRefContent = normalizeText(refMaterial.getContent());
                        logger.debug("Comparing segment: '{}' with reference: '{}'", 
                                    segment.substring(0, Math.min(50, segment.length())), 
                                    refMaterial.getTitle());
                        double similarity = calculateSimilarity(segment, normalizedRefContent);
                        logger.debug("Valid segment {} vs '{}' - Similarity: {:.2f}, Threshold: {}", 
                                    i, refMaterial.getTitle(), similarity, SIMILARITY_THRESHOLD);
                        
                        if (similarity > SIMILARITY_THRESHOLD) {
                            logger.info("PLAGIARISM DETECTED: Valid segment {} matches '{}' with similarity {:.2f}", 
                                      i, refMaterial.getTitle(), similarity);
                            
                            // Find position in original text (using original text for accurate positioning)
                            int startPosition = originalText.indexOf(segment);
                            if (startPosition == -1) {
                                // If not found, try to find approximate position
                                startPosition = originalText.indexOf(segment.substring(0, Math.min(10, segment.length())));
                                if (startPosition == -1) startPosition = 0;
                            }
                            int endPosition = startPosition + segment.length();
                            
                            // Create plagiarism match
                            PlagiarismMatchDto match = new PlagiarismMatchDto();
                            match.setId((long) (matches.size() + 1));
                            match.setSourceUrl(refMaterial.getSourceUrl() != null ? refMaterial.getSourceUrl() : "http://example.com/reference/" + refMaterial.getId());
                            match.setSourceTitle(refMaterial.getTitle() != null ? refMaterial.getTitle() : "Reference Material " + refMaterial.getId());
                            match.setMatchedText(segment);
                            match.setOriginalText(refMaterial.getContent().substring(0, Math.min(100, refMaterial.getContent().length())) + "...");
                            // Simplified math logic: Directly use calculated similarity as percentage
                            match.setSimilarity(similarity * 100.0); // Convert to percentage
                            match.setStartPosition(startPosition);
                            match.setEndPosition(endPosition);
                            
                            matches.add(match);
                            logger.debug("Added match {} to results from valid segment {} with similarity {:.2f}%", matches.size(), i, similarity * 100.0);
                        }
                    } catch (Exception e) {
                        logger.error("Error comparing segment {} with reference '{}': {}", i, refMaterial.getTitle(), e.getMessage(), e);
                    }
                }
                
                // Also compare against provided reference texts (for backward compatibility)
                if (referenceTexts != null && !referenceTexts.isEmpty()) {
                    for (int j = 0; j < referenceTexts.size(); j++) {
                        String reference = referenceTexts.get(j);
                        
                        if (reference == null || reference.trim().isEmpty()) continue;
                        
                        try {
                            // Check similarity with normalized reference
                            String normalizedReference = normalizeText(reference);
                            double similarity = calculateSimilarity(segment, normalizedReference);
                            
                            if (similarity > SIMILARITY_THRESHOLD) {
                                logger.info("PLAGIARISM DETECTED: Segment {} matches reference text {} with similarity {:.2f}", 
                                          i, j, similarity);
                                
                                // Find position in original text (using original text for accurate positioning)
                                int startPosition = originalText.indexOf(segment);
                                if (startPosition == -1) {
                                    // If not found, try to find approximate position
                                    startPosition = originalText.indexOf(segment.substring(0, Math.min(10, segment.length())));
                                    if (startPosition == -1) startPosition = 0;
                                }
                                int endPosition = startPosition + segment.length();
                                
                                // Create a plagiarism match
                                PlagiarismMatchDto match = new PlagiarismMatchDto();
                                match.setId((long) (matches.size() + 1));
                                match.setSourceUrl("http://example.com/reference-text-" + j);
                                match.setSourceTitle("Reference Text " + j);
                                match.setMatchedText(segment);
                                match.setOriginalText(reference.substring(0, Math.min(100, reference.length())) + "...");
                                // Simplified math logic: Directly use calculated similarity as percentage
                                match.setSimilarity(similarity * 100.0); // Convert to percentage
                                match.setStartPosition(startPosition);
                                match.setEndPosition(endPosition);
                                
                                matches.add(match);
                            }
                        } catch (Exception e) {
                            logger.error("Error comparing segment {} with reference text {}: {}", i, j, e.getMessage(), e);
                        }
                    }
                }
            }
            
            logger.info("Plagiarism detection completed. Found {} matches.", matches.size());
            logger.info("Processing statistics: {} segments processed, {} total comparisons made", 
                       processedSegments, totalComparisons);
            
        } catch (OutOfMemoryError e) {
            logger.error("Critical memory error during plagiarism detection - processing terminated", e);
            // Attempt to return any matches found so far
            logger.info("Returning {} partial matches found before memory error", matches.size());
            return matches;
        } catch (Exception e) {
            logger.error("Unexpected error during plagiarism detection - processing terminated", e);
            // Log technical details
            logger.debug("Technical stack trace: ", e);
            return matches; // Return any matches that were found before the error
        }
        
        return matches;
    }

    public double calculateOverallPlagiarismPercentage(List<PlagiarismMatchDto> matches, int originalTextLength) {
        if (originalTextLength <= 0 || matches == null || matches.isEmpty()) {
            logger.debug("Returning 0% - Original text length: {}, Matches: {}", 
                        originalTextLength, matches != null ? matches.size() : "null");
            return 0.0;
        }
        
        logger.info("=== PLAGIARISM PERCENTAGE CALCULATION ===");
        logger.info("Input: {} matches, original text length: {}", matches.size(), originalTextLength);
        
        try {
            // INVISIBLE KILLER #2: GLOBAL OBJECT SCOPE FIX
            // Calculate the total length of plagiarized content
            int plagiarizedLength = 0;
            int validMatches = 0;
            
            for (int i = 0; i < matches.size(); i++) {
                PlagiarismMatchDto match = matches.get(i);
                
                // Validate match object and position data
                if (match == null) {
                    logger.debug("Skipping null match at index {}", i);
                    continue;
                }
                
                Integer startPos = match.getStartPosition();
                Integer endPos = match.getEndPosition();
                
                if (startPos == null || endPos == null) {
                    logger.warn("Match {} has null position data - startPos: {}, endPos: {}", 
                               i, startPos, endPos);
                    continue;
                }
                
                int matchLength = endPos - startPos;
                if (matchLength > 0) {  // Ensure positive match length
                    plagiarizedLength += matchLength;
                    validMatches++;
                    logger.debug("Match {}: position {}-{}, length: {}, running total: {}", 
                                i, startPos, endPos, matchLength, plagiarizedLength);
                } else {
                    logger.warn("Match {} has invalid length: {} (start: {}, end: {})", 
                               i, matchLength, startPos, endPos);
                }
            }
            
            logger.info("Valid matches processed: {}, Total plagiarized length: {}", validMatches, plagiarizedLength);
            
            // Return percentage, ensuring it doesn't exceed 100%
            // Simplified math logic: Cast to double to avoid integer division
            double percentage = ((double) plagiarizedLength) / ((double) originalTextLength) * 100.0;
            logger.info("Plagiarism calculation: ({} / {}) * 100 = {:.2f}%", plagiarizedLength, originalTextLength, percentage);
                        
            // Ensure percentage is between 0 and 100
            double finalPercentage = Math.min(100.0, Math.max(0.0, percentage));
            logger.info("Final plagiarism percentage: {:.2f}%", finalPercentage);
            
            return finalPercentage;
        } catch (Exception e) {
            logger.error("Error calculating plagiarism percentage", e);
            logger.error("Technical details: {}", e.getMessage());
            return 0.0; // Return 0 if calculation fails
        }
    }
    
    /**
     * Normalizes text by removing punctuation, extra whitespaces
     * Preserves Arabic characters and handles multilingual text
     * This improves similarity detection accuracy
     * 
     * INVISIBLE KILLER #3: HIDDEN CHARACTERS FIX
     * Unifies different forms of Arabic Alif and handles special characters
     * 
     * @param text The text to normalize
     * @return Normalized text
     */
    private String normalizeText(String text) {
        if (text == null || text.trim().isEmpty()) {
            return "";
        }
            
        logger.debug("Normalizing text: {}", text.substring(0, Math.min(50, text.length())) + "...");
        
        // Step 1: Unify Arabic Alif characters (ا, أ, إ, آ) - they look similar but have different Unicode codes
        String unifiedAlif = text
            .replace('\u0623', '\u0627')  // أ (hamza on alif) → ا (alif)
            .replace('\u0625', '\u0627')  // إ (hamza below alif) → ا (alif)
            .replace('\u0622', '\u0627'); // آ (madda on alif) → ا (alif)
        
        // Step 2: Remove diacritics (tashkeel) that don't affect meaning
        String withoutDiacritics = unifiedAlif
            .replaceAll("[\u064B-\u065F]", ""); // Arabic diacritics range
        
        // Step 3: For Arabic and other languages, preserve the script characters but remove common punctuation
        // Use a more specific regex that excludes Arabic characters
        String normalized = withoutDiacritics
            // Keep Arabic letters, digits, and Arabic diacritics
            .replaceAll("[\p{Punct}&&[^\u0600-\u06FF\u0750-\u077F\u08A0-\u08FF\uFB50-\uFDFF\uFE70-\uFEFF]]", "")  // Remove punctuation except Arabic script
            .replaceAll("[\s\u2000-\u206F\u2E00-\u2E7F]+", " ")  // Replace various whitespace and punctuation with single space
            .trim();
                
        logger.debug("Original: {}", text.substring(0, Math.min(30, text.length())));
        logger.debug("Unified Alif: {}", unifiedAlif.substring(0, Math.min(30, unifiedAlif.length())));
        logger.debug("Without diacritics: {}", withoutDiacritics.substring(0, Math.min(30, withoutDiacritics.length())));
        logger.debug("Final normalized: {}", normalized.substring(0, Math.min(30, normalized.length())));
        logger.debug("Length change: {} → {}", text.length(), normalized.length());
            
        return normalized;
    }
    
    /**
     * Load minimal fallback reference materials when database is unavailable
     * This ensures the system can still function in degraded mode
     * 
     * @return List of minimal reference materials
     */
    /**
     * Creates a debug test match with 99.9% similarity when DEBUG_TEST is found in text
     */
    private List<PlagiarismMatchDto> createDebugTestMatch(String originalText) {
        List<PlagiarismMatchDto> matches = new ArrayList<>();
        
        PlagiarismMatchDto match = new PlagiarismMatchDto();
        match.setId(1L);
        match.setSourceUrl("http://debug.example.com/debug-test-bypass");
        match.setSourceTitle("DEBUG TEST BYPASS - 99.9% MATCH");
        match.setMatchedText(originalText.length() > 100 ? 
            originalText.substring(0, 100) + "..." : originalText);
        match.setOriginalText("This is a debug test match created when 'DEBUG_TEST' was found in the uploaded text. " +
            "All normal detection logic was bypassed to return exactly 99.9% similarity.");
        match.setSimilarity(99.9); // Exactly 99.9% as requested
        match.setStartPosition(0);
        match.setEndPosition(originalText.length());
        
        matches.add(match);
        logger.warn("Created debug test match: 99.9% similarity over {} characters", 
                   originalText.length());
        
        return matches;
    }
    
    private List<ReferenceMaterial> loadFallbackReferenceMaterials() {
        logger.warn("=== FALLBACK MODE ACTIVATED ===");
        logger.warn("Database connection failed, loading minimal reference materials");
        
        List<ReferenceMaterial> fallbackMaterials = new ArrayList<>();
        
        // Arabic academic reference materials
        ReferenceMaterial rm1 = new ReferenceMaterial();
        rm1.setId(1L);
        rm1.setTitle("مقدمة في علم الحاسوب - النص المرجعي");
        rm1.setAuthor("النظام");
        rm1.setContent("علم الحاسوب هو مجال يدرس الأنظمة الحاسوبية والحوسبة. يتناول هذا العلم تصميم وتحليل الخوارزميات والهياكل البيانية والبرمجة.");
        rm1.setLanguage("ar");
        rm1.setCategory("academic");
        rm1.setIsActive(true);
        fallbackMaterials.add(rm1);
        
        ReferenceMaterial rm2 = new ReferenceMaterial();
        rm2.setId(2L);
        rm2.setTitle("البرمجة الشيئية - المفاهيم الأساسية");
        rm2.setAuthor("النظام");
        rm2.setContent("البرمجة الشيئية هي نموذج برمجي يعتمد على مفاهيم الكائنات والصفوف والوراثة. تساعد هذه الطريقة في تنظيم الكود وإعادة استخدامه.");
        rm2.setLanguage("ar");
        rm2.setCategory("academic");
        rm2.setIsActive(true);
        fallbackMaterials.add(rm2);
        
        ReferenceMaterial rm3 = new ReferenceMaterial();
        rm3.setId(3L);
        rm3.setTitle("قواعد البيانات العلائقية");
        rm3.setAuthor("النظام");
        rm3.setContent("قواعد البيانات العلائقية تنظم البيانات في جداول مرتبطة ببعضها البعض. تستخدم لغة SQL للاستعلام والتحكم في البيانات.");
        rm3.setLanguage("ar");
        rm3.setCategory("academic");
        rm3.setIsActive(true);
        fallbackMaterials.add(rm3);
        
        logger.info("Loaded {} fallback reference materials", fallbackMaterials.size());
        return fallbackMaterials;
    }
}