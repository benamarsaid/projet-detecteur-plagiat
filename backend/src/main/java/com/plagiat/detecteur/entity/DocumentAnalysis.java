package com.plagiat.detecteur.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "document_analyses")
public class DocumentAnalysis {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "user_id")
	private User user;
	
	@Column(name = "document_name")
	private String documentName;
	
	@Column(name = "document_type")
	private String documentType;
	
	@Column(name = "document_size")
	private Long documentSize;
	
	@Column(columnDefinition = "LONGTEXT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci")
	private String content;
	
	@Column(name = "analysis_result", columnDefinition = "LONGTEXT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci")
	private String analysisResult;
	
	@Column(name = "plagiarism_percentage")
	private Double plagiarismPercentage;
	
	@Column(name = "created_at")
	private LocalDateTime createdAt;
	
	@Column(name = "updated_at")
	private LocalDateTime updatedAt;
	
	@OneToMany(mappedBy = "documentAnalysis", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
	private List<PlagiarismMatch> plagiarismMatches;

	// Constructors
	public DocumentAnalysis() {}
	
	public DocumentAnalysis(User user, String documentName, String documentType, Long documentSize, String content) {
		this.user = user;
		this.documentName = documentName;
		this.documentType = documentType;
		this.documentSize = documentSize;
		this.content = content;
		this.createdAt = LocalDateTime.now();
		this.updatedAt = LocalDateTime.now();
	}

	// Getters and Setters
	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public User getUser() {
		return user;
	}

	public void setUser(User user) {
		this.user = user;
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

	public LocalDateTime getUpdatedAt() {
		return updatedAt;
	}

	public void setUpdatedAt(LocalDateTime updatedAt) {
		this.updatedAt = updatedAt;
	}

	public List<PlagiarismMatch> getPlagiarismMatches() {
		return plagiarismMatches;
	}

	public void setPlagiarismMatches(List<PlagiarismMatch> plagiarismMatches) {
		this.plagiarismMatches = plagiarismMatches;
	}
}