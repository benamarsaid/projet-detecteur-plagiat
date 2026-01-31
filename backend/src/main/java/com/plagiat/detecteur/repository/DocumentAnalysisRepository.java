package com.plagiat.detecteur.repository;

import com.plagiat.detecteur.entity.DocumentAnalysis;
import com.plagiat.detecteur.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface DocumentAnalysisRepository extends JpaRepository<DocumentAnalysis, Long> {
    List<DocumentAnalysis> findByUserOrderByCreatedAtDesc(User user);
    List<DocumentAnalysis> findByUserIdOrderByCreatedAtDesc(Long userId);
}