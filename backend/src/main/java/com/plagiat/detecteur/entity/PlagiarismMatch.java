package com.plagiat.detecteur.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "plagiarism_matches")
public class PlagiarismMatch {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "document_analysis_id")
	private DocumentAnalysis documentAnalysis;
	
	@Column(name = "source_url")
	private String sourceUrl;
	
	@Column(name = "source_title")
	private String sourceTitle;
	
	@Column(name = "matched_text", columnDefinition = "LONGTEXT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci")
	private String matchedText;
	
	@Column(name = "original_text", columnDefinition = "LONGTEXT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci")
	private String originalText;
	
	private Double similarity;
	
	@Column(name = "start_position")
	private Integer startPosition;
	
	@Column(name = "end_position")
	private Integer endPosition;

	// Constructors
	public PlagiarismMatch() {}
	
	public PlagiarismMatch(DocumentAnalysis documentAnalysis, String sourceUrl, String sourceTitle, 
	                      String matchedText, String originalText, Double similarity) {
		this.documentAnalysis = documentAnalysis;
		this.sourceUrl = sourceUrl;
		this.sourceTitle = sourceTitle;
		this.matchedText = matchedText;
		this.originalText = originalText;
		this.similarity = similarity;
	}

	// Getters and Setters
	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public DocumentAnalysis getDocumentAnalysis() {
		return documentAnalysis;
	}

	public void setDocumentAnalysis(DocumentAnalysis documentAnalysis) {
		this.documentAnalysis = documentAnalysis;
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