package com.weavers.vrt;

import com.weavers.vrt.api.FigmaService;
import com.weavers.vrt.image.ImageComparisonService;
import com.weavers.vrt.model.ComparisonResult;
import com.weavers.vrt.model.ImageDifference;
import com.weavers.vrt.report.ReportGenerator;
import com.weavers.vrt.selenium.ScreenshotService;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

/**
 * Main class for performing visual regression testing between Figma designs and HTML implementations
 */
public class VisualRegressionTester {
    
    private final FigmaService figmaService;
    private final ScreenshotService screenshotService;
    private final ImageComparisonService imageComparisonService;
    private final ReportGenerator reportGenerator;
    
    public VisualRegressionTester(String figmaPersonalAccessToken) {
        this.figmaService = new FigmaService(figmaPersonalAccessToken);
        this.screenshotService = new ScreenshotService();
        this.imageComparisonService = new ImageComparisonService();
        this.reportGenerator = new ReportGenerator();
    }
    
    /**
     * Perform visual regression test between a Figma design and an HTML page
     *
     * @param figmaFileId The ID of the Figma file
     * @param figmaNodeId The ID of the specific node/frame in the Figma file
     * @param htmlUrl The URL of the HTML page to compare against
     * @param outputDirectory Directory where output files will be saved
     * @param viewportSize The viewport size to use for the HTML screenshot
     * @return ComparisonResult containing the results of the comparison
     * @throws IOException If there's an error during the process
     */
    public ComparisonResult performVisualRegressionTest(
            String figmaFileId, 
            String figmaNodeId, 
            String htmlUrl, 
            String outputDirectory,
            ScreenshotService.ViewportSize viewportSize) throws IOException {
        
        // Create output directory if it doesn't exist
        Files.createDirectories(Paths.get(outputDirectory));
        
        // Step 1: Download Figma image
        System.out.println("Downloading Figma image...");
        String figmaImageUrl = figmaService.getImageUrlForNode(figmaFileId, figmaNodeId, 2.0, "png");
        if (figmaImageUrl == null || figmaImageUrl.isEmpty()) {
            throw new IOException("Failed to get Figma image URL");
        }
        
        String figmaImagePath = outputDirectory + "/figma_" + figmaNodeId + ".png";
        downloadImage(figmaImageUrl, figmaImagePath);
        
        // Step 2: Capture HTML screenshot
        System.out.println("Capturing HTML screenshot...");
        String htmlScreenshotPath = outputDirectory + "/html_" + sanitizeFilename(htmlUrl) + ".png";
        screenshotService.captureFullPageScreenshot(
            htmlUrl, 
            htmlScreenshotPath, 
            viewportSize, 
            ScreenshotService.BrowserType.CHROME
        );
        
        // Step 3: Compare images
        System.out.println("Comparing images...");
        String diffImagePath = outputDirectory + "/diff_" + figmaNodeId + "_" + sanitizeFilename(htmlUrl) + ".png";
        ImageDifference imageDifference = imageComparisonService.compareImages(figmaImagePath, htmlScreenshotPath, diffImagePath);
        
        // Step 4: Generate issue descriptions
        List<String> detectedIssues = imageComparisonService.generateIssueDescriptions(
            imageDifference, 
            figmaImagePath, 
            htmlScreenshotPath
        );
        
        // Step 5: Determine severity
        String severity = imageComparisonService.classifySeverity(imageDifference);
        
        // Step 6: Create comparison result
        ComparisonResult result = new ComparisonResult(
            figmaImagePath,
            htmlScreenshotPath,
            diffImagePath,
            imageDifference.getPercentageDifference(),
            detectedIssues,
            severity
        );
        
        // Step 7: Generate report
        System.out.println("Generating report...");
        String reportPath = outputDirectory + "/report_" + figmaNodeId + "_" + sanitizeFilename(htmlUrl) + ".html";
        reportGenerator.generateHtmlReport(result, reportPath);
        result.setReportPath(reportPath);
        
        System.out.println("Visual regression test completed!");
        System.out.println("Report saved to: " + reportPath);
        System.out.println("Severity: " + severity);
        System.out.println("Mismatch percentage: " + String.format("%.2f", imageDifference.getPercentageDifference()) + "%");
        
        return result;
    }
    
    /**
     * Download an image from a URL to a local file
     */
    private void downloadImage(String imageUrl, String outputPath) throws IOException {
        try (java.io.InputStream in = new URL(imageUrl).openStream()) {
            Files.copy(in, Paths.get(outputPath));
        }
    }
    
    /**
     * Sanitize filename by replacing invalid characters
     */
    private String sanitizeFilename(String filename) {
        return filename.replaceAll("[^a-zA-Z0-9.-]", "_");
    }
    
    /**
     * Main method to demonstrate usage
     */
    public static void main(String[] args) {
        if (args.length < 4) {
            System.out.println("Usage: java VisualRegressionTester <figma_personal_access_token> <figma_file_id> <figma_node_id> <html_url> [output_directory] [viewport_size]");
            System.out.println("Example: java VisualRegressionTester <token> f1234567890 n1234567890 https://example.com/output /tmp/desktop");
            System.out.println("Viewport sizes: desktop (1920x1080), tablet (768x1024), mobile (375x667)");
            return;
        }
        
        String token = args[0];
        String fileId = args[1];
        String nodeId = args[2];
        String htmlUrl = args[3];
        String outputDir = args.length > 4 ? args[4] : "./vrt_results";
        
        ScreenshotService.ViewportSize viewportSize = ScreenshotService.ViewportSize.DESKTOP;
        if (args.length > 5) {
            String sizeStr = args[5].toLowerCase();
            switch (sizeStr) {
                case "tablet":
                    viewportSize = ScreenshotService.ViewportSize.TABLET;
                    break;
                case "mobile":
                    viewportSize = ScreenshotService.ViewportSize.MOBILE;
                    break;
                case "desktop":
                    viewportSize = ScreenshotService.ViewportSize.DESKTOP;
                    break;
            }
        }
        
        try {
            VisualRegressionTester tester = new VisualRegressionTester(token);
            tester.performVisualRegressionTest(fileId, nodeId, htmlUrl, outputDir, viewportSize);
        } catch (Exception e) {
            System.err.println("Error during visual regression test: " + e.getMessage());
            e.printStackTrace();
        }
    }
}