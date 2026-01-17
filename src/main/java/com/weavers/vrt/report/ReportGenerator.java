package com.weavers.vrt.report;

import com.weavers.vrt.model.ComparisonResult;
import com.weavers.vrt.model.ImageDifference;

import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Generates HTML reports for visual regression tests
 */
public class ReportGenerator {
    
    /**
     * Generate an HTML report for the comparison result
     *
     * @param result The comparison result to include in the report
     * @param outputPath Path where the HTML report will be saved
     * @throws IOException If there's an error writing the report
     */
    public void generateHtmlReport(ComparisonResult result, String outputPath) throws IOException {
        StringBuilder html = new StringBuilder();
        
        html.append("<!DOCTYPE html>\n")
            .append("<html lang=\"en\">\n")
            .append("<head>\n")
            .append("    <meta charset=\"UTF-8\">\n")
            .append("    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\n")
            .append("    <title>Visual Regression Test Report</title>\n")
            .append("    <style>\n")
            .append("        body { font-family: Arial, sans-serif; margin: 20px; background-color: #f5f5f5; }\n")
            .append("        .container { max-width: 1200px; margin: 0 auto; background-color: white; padding: 20px; border-radius: 8px; box-shadow: 0 2px 10px rgba(0,0,0,0.1); }\n")
            .append("        h1 { color: #333; border-bottom: 2px solid #007acc; padding-bottom: 10px; }\n")
            .append("        .summary { background-color: #f9f9f9; padding: 15px; border-radius: 5px; margin: 20px 0; }\n")
            .append("        .severity-high { background-color: #ffebee; border-left: 5px solid #f44336; }\n")
            .append("        .severity-medium { background-color: #fff3e0; border-left: 5px solid #ff9800; }\n")
            .append("        .severity-low { background-color: #e8f5e8; border-left: 5px solid #4caf50; }\n")
            .append("        .severity-pass { background-color: #e8f5e8; border-left: 5px solid #4caf50; }\n")
            .append("        .image-section { display: flex; flex-wrap: wrap; gap: 20px; margin: 20px 0; }\n")
            .append("        .image-container { flex: 1; min-width: 300px; }\n")
            .append("        .image-container h3 { margin-top: 0; color: #555; }\n")
            .append("        .image-container img { max-width: 100%; height: auto; border: 1px solid #ddd; border-radius: 4px; }\n")
            .append("        .issues-list { list-style-type: none; padding: 0; }\n")
            .append("        .issues-list li { padding: 8px; margin: 5px 0; background-color: #f0f0f0; border-radius: 4px; }\n")
            .append("        .stats { display: flex; gap: 20px; margin: 15px 0; flex-wrap: wrap; }\n")
            .append("        .stat-box { padding: 10px; border-radius: 5px; min-width: 150px; text-align: center; }\n")
            .append("        .stat-value { font-size: 24px; font-weight: bold; color: #007acc; }\n")
            .append("        .stat-label { font-size: 14px; color: #666; }\n")
            .append("    </style>\n")
            .append("</head>\n")
            .append("<body>\n")
            .append("    <div class=\"container\">\n")
            .append("        <h1>Visual Regression Test Report</h1>\n")
            .append("        <p><strong>Generated:</strong> ").append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))).append("</p>\n")
            .append("        \n")
            .append("        <div class=\"summary ")
            .append(getClassForSeverity(result.getSeverity()))
            .append("\">\n")
            .append("            <h2>Test Summary</h2>\n")
            .append("            <div class=\"stats\">\n")
            .append("                <div class=\"stat-box\">\n")
            .append("                    <div class=\"stat-value\">").append(String.format("%.2f", result.getMismatchPercentage())).append("%</div>\n")
            .append("                    <div class=\"stat-label\">Mismatch</div>\n")
            .append("                </div>\n")
            .append("                <div class=\"stat-box\">\n")
            .append("                    <div class=\"stat-value\">").append(result.getSeverity()).append("</div>\n")
            .append("                    <div class=\"stat-label\">Severity</div>\n")
            .append("                </div>\n")
            .append("            </div>\n")
            .append("            <p><strong>Test Status:</strong> ").append(getStatusText(result.getSeverity())).append("</p>\n")
            .append("        </div>\n")
            .append("        \n")
            .append("        <div class=\"image-section\">\n")
            .append("            <div class=\"image-container\">\n")
            .append("                <h3>Figma Design Reference</h3>\n")
            .append("                <img src=\"").append(result.getFigmaImageUrl()).append("\" alt=\"Figma Design\">\n")
            .append("            </div>\n")
            .append("            <div class=\"image-container\">\n")
            .append("                <h3>HTML Implementation</h3>\n")
            .append("                <img src=\"").append(result.getHtmlScreenshotPath()).append("\" alt=\"HTML Screenshot\">\n")
            .append("            </div>\n")
            .append("        </div>\n")
            .append("        \n")
            .append("        <div class=\"image-section\">\n")
            .append("            <div class=\"image-container\">\n")
            .append("                <h3>Difference Visualization</h3>\n")
            .append("                <p><em>Red pixels indicate mismatches, yellow pixels indicate minor differences</em></p>\n")
            .append("                <img src=\"").append(result.getDiffImagePath()).append("\" alt=\"Difference Image\">\n")
            .append("            </div>\n")
            .append("        </div>\n")
            .append("        \n")
            .append("        <div class=\"summary\">\n")
            .append("            <h2>Detected Issues</h2>\n")
            .append("            <ul class=\"issues-list\">\n");
            
        for (String issue : result.getDetectedIssues()) {
            html.append("                <li>").append(issue).append("</li>\n");
        }
        
        html.append("            </ul>\n")
            .append("        </div>\n")
            .append("        \n")
            .append("        <div class=\"summary\">\n")
            .append("            <h2>Technical Details</h2>\n")
            .append("            <p><strong>Figma Image URL:</strong> ").append(result.getFigmaImageUrl()).append("</p>\n")
            .append("            <p><strong>HTML Screenshot:</strong> ").append(result.getHtmlScreenshotPath()).append("</p>\n")
            .append("            <p><strong>Difference Image:</strong> ").append(result.getDiffImagePath()).append("</p>\n")
            .append("        </div>\n")
            .append("    </div>\n")
            .append("</body>\n")
            .append("</html>");
        
        try (FileWriter writer = new FileWriter(outputPath)) {
            writer.write(html.toString());
        }
    }
    
    /**
     * Helper method to get CSS class based on severity
     */
    private String getClassForSeverity(String severity) {
        switch (severity.toUpperCase()) {
            case "CRITICAL":
                return "severity-high";
            case "MAJOR":
                return "severity-medium";
            case "MINOR":
                return "severity-low";
            default:
                return "severity-pass";
        }
    }
    
    /**
     * Helper method to get status text based on severity
     */
    private String getStatusText(String severity) {
        switch (severity.toUpperCase()) {
            case "CRITICAL":
                return "FAILED - Critical Issues Found";
            case "MAJOR":
                return "FAILED - Major Issues Found";
            case "MINOR":
                return "WARNING - Minor Issues Found";
            default:
                return "PASSED - No Significant Issues";
        }
    }
}