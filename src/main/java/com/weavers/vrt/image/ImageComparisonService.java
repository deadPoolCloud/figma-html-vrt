package com.weavers.vrt.image;

import com.weavers.vrt.model.ImageDifference;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Service class for comparing images and detecting visual differences
 */
public class ImageComparisonService {
    

    
    private static final int COLOR_THRESHOLD = 10; // Max allowed difference per RGB channel
    private static final double MISMATCH_THRESHOLD_PERCENTAGE = 1.0; // 1% threshold
    
    /**
     * Compare two images and generate a difference image highlighting mismatches
     *
     * @param figmaImagePath Path to the Figma design image
     * @param htmlImagePath Path to the HTML screenshot
     * @param outputPath Path where the difference image will be saved
     * @return ImageDifference object containing detailed difference information
     * @throws IOException If there's an error reading/writing images
     */
    public ImageDifference compareImages(String figmaImagePath, String htmlImagePath, String outputPath) throws IOException {
        BufferedImage figmaImage = ImageIO.read(new File(figmaImagePath));
        BufferedImage htmlImage = ImageIO.read(new File(htmlImagePath));
        
        // Resize images to the same dimensions if needed
        int maxWidth = Math.max(figmaImage.getWidth(), htmlImage.getWidth());
        int maxHeight = Math.max(figmaImage.getHeight(), htmlImage.getHeight());
        
        if (figmaImage.getWidth() != htmlImage.getWidth() || figmaImage.getHeight() != htmlImage.getHeight()) {
            figmaImage = resizeImage(figmaImage, maxWidth, maxHeight);
            htmlImage = resizeImage(htmlImage, maxWidth, maxHeight);
        }
        
        BufferedImage diffImage = createDifferenceImage(figmaImage, htmlImage);
        ImageIO.write(diffImage, "PNG", new File(outputPath));
        
        int totalPixels = maxWidth * maxHeight;
        int differentPixels = countDifferentPixels(figmaImage, htmlImage);
        double percentageDifference = (double) differentPixels / totalPixels * 100;
        
        ImageDifference result = new ImageDifference(totalPixels, differentPixels, percentageDifference);
        
        // Analyze specific types of differences
        analyzeImageCharacteristics(figmaImage, htmlImage, result);
        
        return result;
    }
    
    /**
     * Create a difference image that highlights mismatched pixels in red
     */
    private BufferedImage createDifferenceImage(BufferedImage img1, BufferedImage img2) {
        int width = Math.max(img1.getWidth(), img2.getWidth());
        int height = Math.max(img1.getHeight(), img2.getHeight());
        
        BufferedImage diffImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                int rgb1 = getPixelRGB(img1, x, y);
                int rgb2 = getPixelRGB(img2, x, y);
                
                if (rgb1 != rgb2) {
                    // Calculate color difference
                    int r1 = (rgb1 >> 16) & 0xFF;
                    int g1 = (rgb1 >> 8) & 0xFF;
                    int b1 = rgb1 & 0xFF;
                    
                    int r2 = (rgb2 >> 16) & 0xFF;
                    int g2 = (rgb2 >> 8) & 0xFF;
                    int b2 = rgb2 & 0xFF;
                    
                    int dr = Math.abs(r1 - r2);
                    int dg = Math.abs(g1 - g2);
                    int db = Math.abs(b1 - b2);
                    
                    // If the difference is above threshold, mark as red
                    if (dr > COLOR_THRESHOLD || dg > COLOR_THRESHOLD || db > COLOR_THRESHOLD) {
                        diffImage.setRGB(x, y, Color.RED.getRGB());
                    } else {
                        // Small difference, mark as yellow
                        diffImage.setRGB(x, y, Color.YELLOW.getRGB());
                    }
                } else {
                    // Same pixel, copy from original
                    diffImage.setRGB(x, y, rgb1);
                }
            }
        }
        
        return diffImage;
    }
    
    /**
     * Count the number of pixels that differ between two images
     */
    private int countDifferentPixels(BufferedImage img1, BufferedImage img2) {
        int width = Math.max(img1.getWidth(), img2.getWidth());
        int height = Math.max(img1.getHeight(), img2.getHeight());
        int differentPixels = 0;
        
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                int rgb1 = getPixelRGB(img1, x, y);
                int rgb2 = getPixelRGB(img2, x, y);
                
                if (rgb1 != rgb2) {
                    int r1 = (rgb1 >> 16) & 0xFF;
                    int g1 = (rgb1 >> 8) & 0xFF;
                    int b1 = rgb1 & 0xFF;
                    
                    int r2 = (rgb2 >> 16) & 0xFF;
                    int g2 = (rgb2 >> 8) & 0xFF;
                    int b2 = rgb2 & 0xFF;
                    
                    int dr = Math.abs(r1 - r2);
                    int dg = Math.abs(g1 - g2);
                    int db = Math.abs(b1 - b2);
                    
                    if (dr > COLOR_THRESHOLD || dg > COLOR_THRESHOLD || db > COLOR_THRESHOLD) {
                        differentPixels++;
                    }
                }
            }
        }
        
        return differentPixels;
    }
    
    /**
     * Get pixel RGB value, handling out-of-bounds coordinates
     */
    private int getPixelRGB(BufferedImage img, int x, int y) {
        if (x >= img.getWidth() || y >= img.getHeight()) {
            return Color.WHITE.getRGB(); // Treat out-of-bounds as white
        }
        return img.getRGB(x, y);
    }
    
    /**
     * Resize image to target dimensions using Java2D
     */
    private BufferedImage resizeImage(BufferedImage originalImage, int targetWidth, int targetHeight) {
        BufferedImage resizedImage = new BufferedImage(targetWidth, targetHeight, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics2D = resizedImage.createGraphics();
        graphics2D.drawImage(originalImage, 0, 0, targetWidth, targetHeight, null);
        graphics2D.dispose();
        return resizedImage;
    }
    
    /**
     * Analyze specific characteristics of image differences
     */
    private void analyzeImageCharacteristics(BufferedImage figmaImage, BufferedImage htmlImage, ImageDifference result) {
        // Check for general color mismatches
        result.setHasColorMismatch(checkForColorMismatches(figmaImage, htmlImage));
        
        // Check for size differences (already handled by resizing)
        result.setHasSizeDifference(figmaImage.getWidth() != htmlImage.getWidth() || 
                                  figmaImage.getHeight() != htmlImage.getHeight());
        
        // Check for position differences (simple implementation)
        result.setHasPositionDifference(checkForPositionDifferences(figmaImage, htmlImage));
        
        // Find alignment offsets
        findAlignmentOffsets(figmaImage, htmlImage, result);
    }
    
    /**
     * Check if there are color mismatches between images
     */
    private boolean checkForColorMismatches(BufferedImage img1, BufferedImage img2) {
        int width = Math.min(img1.getWidth(), img2.getWidth());
        int height = Math.min(img1.getHeight(), img2.getHeight());
        
        int mismatchCount = 0;
        int totalChecked = 0;
        
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                int rgb1 = img1.getRGB(x, y);
                int rgb2 = img2.getRGB(x, y);
                
                if (rgb1 != rgb2) {
                    int r1 = (rgb1 >> 16) & 0xFF;
                    int g1 = (rgb1 >> 8) & 0xFF;
                    int b1 = rgb1 & 0xFF;
                    
                    int r2 = (rgb2 >> 16) & 0xFF;
                    int g2 = (rgb2 >> 8) & 0xFF;
                    int b2 = rgb2 & 0xFF;
                    
                    int dr = Math.abs(r1 - r2);
                    int dg = Math.abs(g1 - g2);
                    int db = Math.abs(b1 - b2);
                    
                    if (dr > COLOR_THRESHOLD || dg > COLOR_THRESHOLD || db > COLOR_THRESHOLD) {
                        mismatchCount++;
                    }
                    totalChecked++;
                }
            }
        }
        
        // Consider color mismatch significant if more than 1% of pixels are different
        return totalChecked > 0 && ((double) mismatchCount / totalChecked) > 0.01;
    }
    
    /**
     * Check for position differences by comparing edge patterns
     */
    private boolean checkForPositionDifferences(BufferedImage img1, BufferedImage img2) {
        // Simple check: compare a few strategic points to detect shifts
        int[] testPointsX = {img1.getWidth()/4, img1.getWidth()/2, 3*img1.getWidth()/4};
        int[] testPointsY = {img1.getHeight()/4, img1.getHeight()/2, 3*img1.getHeight()/4};
        
        for (int x : testPointsX) {
            for (int y : testPointsY) {
                if (x < img1.getWidth() && y < img1.getHeight() && 
                    x < img2.getWidth() && y < img2.getHeight()) {
                    if (Math.abs(getPixelRGB(img1, x, y) - getPixelRGB(img2, x, y)) > 100) {
                        return true;
                    }
                }
            }
        }
        
        return false;
    }
    
    /**
     * Find alignment offset between images
     */
    private void findAlignmentOffsets(BufferedImage img1, BufferedImage img2, ImageDifference result) {
        // For now, we'll do a basic alignment check by comparing the first few rows/columns
        // A more sophisticated algorithm would perform correlation matching
        
        // Check horizontal offset by comparing first few rows
        int offsetX = 0, offsetY = 0;
        
        // Basic implementation - in real scenario, use cross-correlation
        // For now, just set to 0 as we're resizing to same dimensions
        result.setAlignmentOffsetX(offsetX);
        result.setAlignmentOffsetY(offsetY);
    }
    
    /**
     * Classify severity based on difference metrics
     */
    public String classifySeverity(ImageDifference diff) {
        double percentage = diff.getPercentageDifference();
        
        if (percentage > 10.0) {
            return "CRITICAL";
        } else if (percentage > 3.0) {
            return "MAJOR";
        } else if (percentage > 0.5) {
            return "MINOR";
        } else {
            return "PASS";
        }
    }
    
    /**
     * Generate human-readable issue descriptions based on the differences found
     */
    public List<String> generateIssueDescriptions(ImageDifference diff, String figmaImagePath, String htmlImagePath) {
        List<String> issues = new ArrayList<>();
        
        try {
            BufferedImage figmaImg = ImageIO.read(new File(figmaImagePath));
            BufferedImage htmlImg = ImageIO.read(new File(htmlImagePath));
            
            if (diff.isHasSizeDifference()) {
                issues.add(String.format("Size mismatch: Figma (%dx%d) vs HTML (%dx%d)", 
                    figmaImg.getWidth(), figmaImg.getHeight(),
                    htmlImg.getWidth(), htmlImg.getHeight()));
            }
            
            if (diff.isHasColorMismatch()) {
                issues.add(String.format("Color differences detected in %.2f%% of pixels", 
                    diff.getPercentageDifference()));
            }
            
            if (diff.getAlignmentOffsetX() != 0 || diff.getAlignmentOffsetY() != 0) {
                issues.add(String.format("Alignment offset detected: X=%dpx, Y=%dpx", 
                    diff.getAlignmentOffsetX(), diff.getAlignmentOffsetY()));
            }
            
            if (diff.getPercentageDifference() > 0) {
                issues.add(String.format("%.2f%% of pixels show differences", 
                    diff.getPercentageDifference()));
            }
            
        } catch (IOException e) {
            issues.add("Could not read images to analyze differences: " + e.getMessage());
        }
        
        return issues.isEmpty() ? List.of("No significant visual differences detected") : issues;
    }
}