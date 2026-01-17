package com.weavers.vrt.util;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Utility class for file operations
 */
public class FileUtils {

    /**
     * Create parent directories for a file if they don't exist
     */
    public static void createDirectoriesIfNeeded(File file) {
        Path parent = file.toPath().getParent();
        if (parent != null) {
            try {
                Files.createDirectories(parent);
            } catch (IOException e) {
                throw new RuntimeException("Failed to create dir for: " + file, e);
            }
        }
    }
    
    /**
     * Clean filename by removing invalid characters
     */
    public static String sanitizeFileName(String fileName) {
        return fileName.replaceAll("[^a-zA-Z0-9.-]", "_");
    }
    
    /**
     * Check if a file exists
     */
    public static boolean fileExists(String filePath) {
        return Files.exists(Path.of(filePath));
    }
}