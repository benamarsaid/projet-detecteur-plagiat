package com.plagiat.detecteur.dto;

import java.time.LocalDateTime;
import java.util.List;

public class DocumentAnalysisDto {
    private Long id;
    private Long userId;
    private String documentName;
    private String documentType;
    private Long documentSize;
    private String content;
    private String analysisResult;
    private Double plagiarismPercentage;
    private LocalDateTime createdAt;
    private List<PlagiarismMatchDto> plagiarismMatches;

    // Constructors
    public DocumentAnalysisDto() {}

    public DocumentAnalysisDto(Long id, Long userId, String documentName, String documentType, 
                              Long documentSize, String content, String analysisResult, 
                              Double plagiarismPercentage, LocalDateTime createdAt) {
        this.id = id;
        this.userId = userId;
        this.documentName = documentName;
        this.documentType = documentType;
        this.documentSize = documentSize;
        this.content = content;
        this.analysisResult = analysisResult;
        this.plagiarismPercentage = plagiarismPercentage;
        this.createdAt = createdAt;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getDocumentName() {
        return documentName;
    }

    public void setDocumentName(String documentName) {
        this.documentName = documentName;
    }

    public String getDocumentType() {
        return documentType;
    }

    public void setDocumentType(String documentType) {
        this.documentType = documentType;
    }

    public Long getDocumentSize() {
        return documentSize;
    }

    public void setDocumentSize(Long documentSize) {
        this.documentSize = documentSize;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getAnalysisResult() {
        return analysisResult;
    }

    public void setAnalysisResult(String analysisResult) {
        this.analysisResult = analysisResult;
    }

    public Double getPlagiarismPercentage() {
        return plagiarismPercentage;
    }

    public void setPlagiarismPercentage(Double plagiarismPercentage) {
        this.plagiarismPercentage = plagiarismPercentage;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public List<PlagiarismMatchDto> getPlagiarismMatches() {
        return plagiarismMatches;
    }

    public void setPlagiarismMatches(List<PlagiarismMatchDto> plagiarismMatches) {
        this.plagiarismMatches = plagiarismMatches;
    }
}