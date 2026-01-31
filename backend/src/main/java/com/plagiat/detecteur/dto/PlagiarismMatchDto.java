package com.plagiat.detecteur.dto;

public class PlagiarismMatchDto {
    private Long id;
    private String sourceUrl;
    private String sourceTitle;
    private String matchedText;
    private String originalText;
    private Double similarity;
    private Integer startPosition;
    private Integer endPosition;

    // Constructors
    public PlagiarismMatchDto() {}

    public PlagiarismMatchDto(Long id, String sourceUrl, String sourceTitle, String matchedText, 
                             String originalText, Double similarity, Integer startPosition, Integer endPosition) {
        this.id = id;
        this.sourceUrl = sourceUrl;
        this.sourceTitle = sourceTitle;
        this.matchedText = matchedText;
        this.originalText = originalText;
        this.similarity = similarity;
        this.startPosition = startPosition;
        this.endPosition = endPosition;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getSourceUrl() {
        return sourceUrl;
    }

    public void setSourceUrl(String sourceUrl) {
        this.sourceUrl = sourceUrl;
    }

    public String getSourceTitle() {
        return sourceTitle;
    }

    public void setSourceTitle(String sourceTitle) {
        this.sourceTitle = sourceTitle;
    }

    public String getMatchedText() {
        return matchedText;
    }

    public void setMatchedText(String matchedText) {
        this.matchedText = matchedText;
    }

    public String getOriginalText() {
        return originalText;
    }

    public void setOriginalText(String originalText) {
        this.originalText = originalText;
    }

    public Double getSimilarity() {
        return similarity;
    }

    public void setSimilarity(Double similarity) {
        this.similarity = similarity;
    }

    public Integer getStartPosition() {
        return startPosition;
    }

    public void setStartPosition(Integer startPosition) {
        this.startPosition = startPosition;
    }

    public Integer getEndPosition() {
        return endPosition;
    }

    public void setEndPosition(Integer endPosition) {
        this.endPosition = endPosition;
    }
}