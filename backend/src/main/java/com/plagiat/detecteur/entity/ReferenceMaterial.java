package com.plagiat.detecteur.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "reference_materials")
public class ReferenceMaterial {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	@Column(name = "title", nullable = false, length = 500)
	private String title;
	
	@Column(name = "author", length = 255)
	private String author;
	
	@Column(name = "source_url", length = 1000)
	private String sourceUrl;
	
	@Column(name = "content", columnDefinition = "LONGTEXT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci")
	private String content;
	
	@Column(name = "content_hash", unique = true, length = 64)
	private String contentHash;
	
	@Column(name = "word_count")
	private Integer wordCount;
	
	@Column(name = "language", length = 10)
	private String language;
	
	@Column(name = "category", length = 100)
	private String category;
	
	@Column(name = "is_active")
	private Boolean isActive = true;
	
	@Column(name = "created_at")
	private LocalDateTime createdAt;
	
	@Column(name = "updated_at")
	private LocalDateTime updatedAt;
	
	// Constructors
	public ReferenceMaterial() {}
	
	public ReferenceMaterial(String title, String author, String sourceUrl, String content) {
		this.title = title;
		this.author = author;
		this.sourceUrl = sourceUrl;
		this.content = content;
		this.createdAt = LocalDateTime.now();
		this.updatedAt = LocalDateTime.now();
		this.wordCount = content != null ? content.trim().split("\\s+").length : 0;
		this.language = "ar"; // Default to Arabic
		this.category = "academic";
	}
	
	// Getters and Setters
	public Long getId() {
		return id;
	}
	
	public void setId(Long id) {
		this.id = id;
	}
	
	public String getTitle() {
		return title;
	}
	
	public void setTitle(String title) {
		this.title = title;
	}
	
	public String getAuthor() {
		return author;
	}
	
	public void setAuthor(String author) {
		this.author = author;
	}
	
	public String getSourceUrl() {
		return sourceUrl;
	}
	
	public void setSourceUrl(String sourceUrl) {
		this.sourceUrl = sourceUrl;
	}
	
	public String getContent() {
		return content;
	}
	
	public void setContent(String content) {
		this.content = content;
		this.wordCount = content != null ? content.trim().split("\\s+").length : 0;
		this.updatedAt = LocalDateTime.now();
	}
	
	public String getContentHash() {
		return contentHash;
	}
	
	public void setContentHash(String contentHash) {
		this.contentHash = contentHash;
	}
	
	public Integer getWordCount() {
		return wordCount;
	}
	
	public void setWordCount(Integer wordCount) {
		this.wordCount = wordCount;
	}
	
	public String getLanguage() {
		return language;
	}
	
	public void setLanguage(String language) {
		this.language = language;
	}
	
	public String getCategory() {
		return category;
	}
	
	public void setCategory(String category) {
		this.category = category;
	}
	
	public Boolean getIsActive() {
		return isActive;
	}
	
	public void setIsActive(Boolean isActive) {
		this.isActive = isActive;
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
	
	@PrePersist
	protected void onCreate() {
		createdAt = LocalDateTime.now();
		updatedAt = LocalDateTime.now();
	}
	
	@PreUpdate
	protected void onUpdate() {
		updatedAt = LocalDateTime.now();
	}
}