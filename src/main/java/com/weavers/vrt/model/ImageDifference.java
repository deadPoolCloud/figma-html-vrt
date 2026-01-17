package com.weavers.vrt.model;

/**
 * Represents detailed information about image differences
 */
public class ImageDifference {
    private int totalPixels;
    private int differentPixels;
    private double percentageDifference;
    private int alignmentOffsetX;
    private int alignmentOffsetY;
    private boolean hasColorMismatch;
    private boolean hasSizeDifference;
    private boolean hasPositionDifference;
    
    // Constructors
    public ImageDifference() {}
    
    public ImageDifference(int totalPixels, int differentPixels, double percentageDifference) {
        this.totalPixels = totalPixels;
        this.differentPixels = differentPixels;
        this.percentageDifference = percentageDifference;
        this.alignmentOffsetX = 0;
        this.alignmentOffsetY = 0;
        this.hasColorMismatch = false;
        this.hasSizeDifference = false;
        this.hasPositionDifference = false;
    }
    
    // Getters and setters
    public int getTotalPixels() { return totalPixels; }
    public void setTotalPixels(int totalPixels) { this.totalPixels = totalPixels; }
    
    public int getDifferentPixels() { return differentPixels; }
    public void setDifferentPixels(int differentPixels) { this.differentPixels = differentPixels; }
    
    public double getPercentageDifference() { return percentageDifference; }
    public void setPercentageDifference(double percentageDifference) { this.percentageDifference = percentageDifference; }
    
    public int getAlignmentOffsetX() { return alignmentOffsetX; }
    public void setAlignmentOffsetX(int alignmentOffsetX) { this.alignmentOffsetX = alignmentOffsetX; }
    
    public int getAlignmentOffsetY() { return alignmentOffsetY; }
    public void setAlignmentOffsetY(int alignmentOffsetY) { this.alignmentOffsetY = alignmentOffsetY; }
    
    public boolean isHasColorMismatch() { return hasColorMismatch; }
    public void setHasColorMismatch(boolean hasColorMismatch) { this.hasColorMismatch = hasColorMismatch; }
    
    public boolean isHasSizeDifference() { return hasSizeDifference; }
    public void setHasSizeDifference(boolean hasSizeDifference) { this.hasSizeDifference = hasSizeDifference; }
    
    public boolean isHasPositionDifference() { return hasPositionDifference; }
    public void setHasPositionDifference(boolean hasPositionDifference) { this.hasPositionDifference = hasPositionDifference; }
    
    @Override
    public String toString() {
        return "ImageDifference{" +
                "totalPixels=" + totalPixels +
                ", differentPixels=" + differentPixels +
                ", percentageDifference=" + percentageDifference +
                ", alignmentOffsetX=" + alignmentOffsetX +
                ", alignmentOffsetY=" + alignmentOffsetY +
                ", hasColorMismatch=" + hasColorMismatch +
                ", hasSizeDifference=" + hasSizeDifference +
                ", hasPositionDifference=" + hasPositionDifference +
                '}';
    }
}