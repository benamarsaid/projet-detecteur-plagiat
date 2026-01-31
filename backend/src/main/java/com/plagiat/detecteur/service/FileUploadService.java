package com.plagiat.detecteur.service;

import com.plagiat.detecteur.util.FileUtils;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;

import org.apache.poi.hwpf.extractor.WordExtractor;
import org.apache.poi.openxml4j.opc.OPCPackage;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.apache.poi.poifs.filesystem.POIFSFileSystem;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.extractor.XWPFWordExtractor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

@Service
public class FileUploadService {

    private static final Logger logger = LoggerFactory.getLogger(FileUploadService.class);

    public String extractText(MultipartFile file) throws IOException {
        String extension = FileUtils.getFileExtension(file.getOriginalFilename());

        if (!FileUtils.isValidFileType(file.getOriginalFilename())) {
            logger.error("File validation failed: filename={}, extension={}", file.getOriginalFilename(), extension);
            throw new IllegalArgumentException("Unsupported file type: " + extension);
        }

        if (!FileUtils.isValidFileSize(file.getSize())) {
            logger.error("File size validation failed: size={} bytes", file.getSize());
            throw new IllegalArgumentException("File size exceeds maximum allowed size of 10MB");
        }

        try (InputStream inputStream = file.getInputStream()) {
            switch (extension.toLowerCase()) {
                case "txt":
                    logger.debug("Extracting text from TXT file: {}", file.getOriginalFilename());
                    return extractFromTxt(inputStream);
                case "pdf":
                    logger.debug("Extracting text from PDF file: {}", file.getOriginalFilename());
                    return extractFromPdf(inputStream);
                case "doc":
                    logger.debug("Extracting text from DOC file: {}", file.getOriginalFilename());
                    return extractFromDoc(inputStream);
                case "docx":
                    logger.debug("Extracting text from DOCX file: {}", file.getOriginalFilename());
                    return extractFromDocx(inputStream);
                default:
                    throw new IllegalArgumentException("Unsupported file type: " + extension);
            }
        } catch (IOException e) {
            logger.error("IO error occurred while processing file: {}", file.getOriginalFilename(), e);
            throw new IOException("Failed to read file: " + e.getMessage(), e);
        } catch (IllegalArgumentException e) {
            logger.error("Invalid argument while processing file: {}", file.getOriginalFilename(), e);
            throw e; // Re-throw as-is
        } catch (Exception e) {
            logger.error("Unexpected error occurred while processing file: {}", file.getOriginalFilename(), e);
            throw new IOException("Failed to process file due to unexpected error: " + e.getMessage(), e);
        }
    }

    private String extractFromTxt(InputStream inputStream) throws IOException {
        return new String(inputStream.readAllBytes(), "UTF-8");
    }

    private String extractFromPdf(InputStream inputStream) throws IOException {
        // Create a temporary file to process the PDF
        File tempFile = null;
        try {
            tempFile = File.createTempFile("pdf_temp_", ".pdf");
            try (FileOutputStream outputStream = new FileOutputStream(tempFile)) {
                inputStream.transferTo(outputStream);
            }

            try (PDDocument document = PDDocument.load(tempFile)) {
                PDFTextStripper stripper = new PDFTextStripper();
                return stripper.getText(document);
            }
        } catch (IOException e) {
            logger.error("IO error occurred while processing PDF file", e);
            throw new IOException("Failed to process PDF file: " + e.getMessage(), e);
        } catch (Exception e) {
            logger.error("Unexpected error occurred while processing PDF file", e);
            throw new IOException("Failed to process PDF file due to unexpected error: " + e.getMessage(), e);
        } finally {
            if (tempFile != null && tempFile.exists()) {
                tempFile.delete(); // Clean up the temporary file
            }
        }
    }

    private String extractFromDoc(InputStream inputStream) throws IOException {
        try (POIFSFileSystem fs = new POIFSFileSystem(inputStream)) {
            try (WordExtractor extractor = new WordExtractor(fs)) {
                return extractor.getText();
            }
        } catch (org.apache.poi.EncryptedDocumentException e) {
            logger.error("Encrypted DOC file detected", e);
            throw new IOException("Cannot process encrypted DOC file", e);
        } catch (org.apache.poi.OldFileFormatException e) {
            logger.error("Old format DOC file detected", e);
            throw new IOException("Cannot process old format DOC file", e);
        } catch (IOException e) {
            logger.error("IO error occurred while processing DOC file", e);
            throw new IOException("Failed to process DOC file: " + e.getMessage(), e);
        } catch (Exception e) {
            logger.error("Unexpected error occurred while processing DOC file", e);
            throw new IOException("Failed to process DOC file due to unexpected error: " + e.getMessage(), e);
        }
    }

    private String extractFromDocx(InputStream inputStream) throws IOException {
        try (OPCPackage pkg = OPCPackage.open(inputStream)) {
            try (XWPFDocument doc = new XWPFDocument(pkg)) {
                try (XWPFWordExtractor extractor = new XWPFWordExtractor(doc)) {
                    return extractor.getText();
                }
            }
        } catch (InvalidFormatException e) {
            logger.error("Invalid DOCX format", e);
            throw new IOException("Invalid DOCX format: " + e.getMessage(), e);
        } catch (org.apache.poi.EncryptedDocumentException e) {
            logger.error("Encrypted DOCX file detected", e);
            throw new IOException("Cannot process encrypted DOCX file", e);
        } catch (IOException e) {
            logger.error("IO error occurred while processing DOCX file", e);
            throw new IOException("Failed to process DOCX file: " + e.getMessage(), e);
        } catch (Exception e) {
            logger.error("Unexpected error occurred while processing DOCX file", e);
            throw new IOException("Failed to process DOCX file due to unexpected error: " + e.getMessage(), e);
        }
    }
}