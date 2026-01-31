package com.plagiat.detecteur.util;

import org.apache.commons.io.FilenameUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public class FileUtils {

    public static final long MAX_FILE_SIZE = 10 * 1024 * 1024; // 10MB
    public static final String[] SUPPORTED_EXTENSIONS = {"txt", "doc", "docx", "pdf"};

    public static boolean isValidFileType(String filename) {
        if (filename == null) {
            return false;
        }
        String extension = FilenameUtils.getExtension(filename).toLowerCase();
        for (String validExt : SUPPORTED_EXTENSIONS) {
            if (validExt.equals(extension)) {
                return true;
            }
        }
        return false;
    }

    public static boolean isValidFileSize(long fileSize) {
        return fileSize <= MAX_FILE_SIZE;
    }

    public static String getFileExtension(String filename) {
        if (filename == null || filename.lastIndexOf('.') == -1) {
            return "";
        }
        return filename.substring(filename.lastIndexOf('.') + 1).toLowerCase();
    }

    public static byte[] extractBytes(MultipartFile file) throws IOException {
        return file.getBytes();
    }
}