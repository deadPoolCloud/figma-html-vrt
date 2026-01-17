package com.weavers.vrt.model;

import java.util.List;

/**
 * Represents the result of comparing a Figma design with an HTML screenshot
 */
public class ComparisonResult {
    private String figmaImageUrl;
    private String htmlScreenshotPath;
    private String diffImagePath;
    private double mismatchPercentage;
    private List<String> detectedIssues;
    private String severity;
    private String reportPath;
    
    // Constructors
    public ComparisonResult() {}
    
    public ComparisonResult(String figmaImageUrl, String htmlScreenshotPath, String diffImagePath, 
                           double mismatchPercentage, List<String> detectedIssues, String severity) {
        this.figmaImageUrl = figmaImageUrl;
        this.htmlScreenshotPath = htmlScreenshotPath;
        this.diffImagePath = diffImagePath;
        this.mismatchPercentage = mismatchPercentage;
        this.detectedIssues = detectedIssues;
        this.severity = severity;
    }
    
    // Getters and setters
    public String getFigmaImageUrl() { return figmaImageUrl; }
    public void setFigmaImageUrl(String figmaImageUrl) { this.figmaImageUrl = figmaImageUrl; }
    
    public String getHtmlScreenshotPath() { return htmlScreenshotPath; }
    public void setHtmlScreenshotPath(String htmlScreenshotPath) { this.htmlScreenshotPath = htmlScreenshotPath; }
    
    public String getDiffImagePath() { return diffImagePath; }
    public void setDiffImagePath(String diffImagePath) { this.diffImagePath = diffImagePath; }
    
    public double getMismatchPercentage() { return mismatchPercentage; }
    public void setMismatchPercentage(double mismatchPercentage) { this.mismatchPercentage = mismatchPercentage; }
    
    public List<String> getDetectedIssues() { return detectedIssues; }
    public void setDetectedIssues(List<String> detectedIssues) { this.detectedIssues = detectedIssues; }
    
    public String getSeverity() { return severity; }
    public void setSeverity(String severity) { this.severity = severity; }
    
    public String getReportPath() { return reportPath; }
    public void setReportPath(String reportPath) { this.reportPath = reportPath; }
    
    @Override
    public String toString() {
        return "ComparisonResult{" +
                "figmaImageUrl='" + figmaImageUrl + '\'' +
                ", htmlScreenshotPath='" + htmlScreenshotPath + '\'' +
                ", diffImagePath='" + diffImagePath + '\'' +
                ", mismatchPercentage=" + mismatchPercentage +
                ", detectedIssues=" + detectedIssues +
                ", severity='" + severity + '\'' +
                ", reportPath='" + reportPath + '\'' +
                '}';
    }
}