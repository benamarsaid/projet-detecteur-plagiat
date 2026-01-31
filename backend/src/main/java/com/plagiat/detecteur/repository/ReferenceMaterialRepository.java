package com.plagiat.detecteur.repository;

import com.plagiat.detecteur.entity.ReferenceMaterial;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface ReferenceMaterialRepository extends JpaRepository<ReferenceMaterial, Long> {
    
    /**
     * Find reference materials by title (case-insensitive partial match)
     */
    List<ReferenceMaterial> findByTitleContainingIgnoreCase(String title);
    
    /**
     * Find reference materials by author (case-insensitive partial match)
     */
    List<ReferenceMaterial> findByAuthorContainingIgnoreCase(String author);
    
    /**
     * Find reference materials by category
     */
    List<ReferenceMaterial> findByCategory(String category);
    
    /**
     * Find reference materials by language
     */
    List<ReferenceMaterial> findByLanguage(String language);
    
    /**
     * Find active reference materials only
     */
    List<ReferenceMaterial> findByIsActiveTrue();
    
    /**
     * Find reference material by content hash (for duplicate detection)
     */
    Optional<ReferenceMaterial> findByContentHash(String contentHash);
    
    /**
     * Find reference materials with content containing specific text
     */
    @Query("SELECT rm FROM ReferenceMaterial rm WHERE rm.content LIKE %:content% AND rm.isActive = true")
    List<ReferenceMaterial> findByContentContaining(@Param("content") String content);
    
    /**
     * Find reference materials by category and language
     */
    List<ReferenceMaterial> findByCategoryAndLanguage(String category, String language);
    
    /**
     * Count active reference materials
     */
    long countByIsActiveTrue();
    
    /**
     * Find reference materials with word count greater than specified value
     */
    List<ReferenceMaterial> findByWordCountGreaterThan(Integer wordCount);
    
    /**
     * Find reference materials created after a specific date
     */
    List<ReferenceMaterial> findByCreatedAtAfter(java.time.LocalDateTime date);
    
    /**
     * Custom query to find similar content using full-text search (if supported)
     */
    @Query(value = "SELECT * FROM reference_materials WHERE MATCH(content) AGAINST(?1 IN NATURAL LANGUAGE MODE) AND is_active = 1 LIMIT 10", nativeQuery = true)
    List<ReferenceMaterial> findSimilarContent(String searchText);
    
    /**
     * Find all active reference materials ordered by creation date (newest first)
     * Optimized for plagiarism detection performance
     */
    @Query("SELECT rm FROM ReferenceMaterial rm WHERE rm.isActive = true ORDER BY rm.createdAt DESC")
    List<ReferenceMaterial> findAllActiveOrderedByNewest();
    
    /**
     * Find reference materials by content hash for duplicate detection
     */
    @Query("SELECT rm FROM ReferenceMaterial rm WHERE rm.contentHash = :contentHash AND rm.isActive = true")
    List<ReferenceMaterial> findByContentHashAndActive(@Param("contentHash") String contentHash);
    
    /**
     * Find reference materials with minimum word count for quality filtering
     */
    @Query("SELECT rm FROM ReferenceMaterial rm WHERE rm.isActive = true AND rm.wordCount >= :minWordCount ORDER BY rm.wordCount DESC")
    List<ReferenceMaterial> findActiveByMinWordCount(@Param("minWordCount") Integer minWordCount);
    
    /**
     * Get statistics about reference materials
     */
    @Query("SELECT COUNT(rm) FROM ReferenceMaterial rm WHERE rm.isActive = true")
    long countActiveMaterials();
    
    @Query("SELECT COUNT(rm) FROM ReferenceMaterial rm WHERE rm.isActive = true AND rm.language = :language")
    long countActiveByLanguage(@Param("language") String language);
    
    @Query("SELECT AVG(rm.wordCount) FROM ReferenceMaterial rm WHERE rm.isActive = true AND rm.wordCount > 0")
    Double getAverageWordCount();
}