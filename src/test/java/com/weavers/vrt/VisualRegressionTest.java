package com.weavers.vrt;

import com.weavers.vrt.selenium.ScreenshotService;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.io.IOException;

/**
 * Sample test demonstrating the usage of the Visual Regression Testing tool
 * This test uses a sample website for demonstration purposes
 */
public class VisualRegressionTest {
    
    // This is a placeholder test - in a real scenario, you would use actual Figma credentials and valid URLs
    @Test(enabled = false) // Disabled by default as it requires real Figma credentials
    public void testVisualRegression() throws IOException {
        // Example values - these would need to be replaced with actual values
        String figmaPersonalAccessToken = System.getenv("FIGMA_TOKEN"); // Should be set as environment variable
        String figmaFileId = "sample_file_id"; // Replace with actual Figma file ID
        String figmaNodeId = "sample_node_id"; // Replace with actual Figma node ID
        String htmlUrl = "https://example.com"; // Replace with actual URL to test
        String outputDirectory = "./test-output/vrt";
        
        // Skip test if no Figma token is provided
        if (figmaPersonalAccessToken == null || figmaPersonalAccessToken.isEmpty()) {
            System.out.println("Skipping test: FIGMA_TOKEN environment variable not set");
            return;
        }
        
        VisualRegressionTester tester = new VisualRegressionTester(figmaPersonalAccessToken);
        var result = tester.performVisualRegressionTest(
            figmaFileId,
            figmaNodeId,
            htmlUrl,
            outputDirectory,
            ScreenshotService.ViewportSize.DESKTOP
        );
        
        // Basic assertions
        Assert.assertNotNull(result);
        Assert.assertTrue(result.getMismatchPercentage() >= 0);
        Assert.assertTrue(result.getDetectedIssues() != null);
        
        System.out.println("Test completed with severity: " + result.getSeverity());
        System.out.println("Mismatch percentage: " + result.getMismatchPercentage() + "%");
        System.out.println("Report generated at: " + result.getReportPath());
    }
    
    @Test
    public void testVisualRegressionDemo() {
        System.out.println("Visual Regression Testing Tool Demo");
        System.out.println("=================================");
        System.out.println("This demo shows how to use the VRT tool:");
        System.out.println("");
        System.out.println("1. Set up your Figma Personal Access Token");
        System.out.println("2. Identify the Figma file ID and node ID you want to test against");
        System.out.println("3. Specify the HTML page URL to compare");
        System.out.println("4. Run the VisualRegressionTester with these parameters");
        System.out.println("");
        System.out.println("Command example:");
        System.out.println("java -cp target/classes:target/dependency/* com.weavers.vrt.VisualRegressionTester");
        System.out.println("  <figma_token> <figma_file_id> <figma_node_id> <html_url> [output_dir] [viewport_size]");
        System.out.println("");
        System.out.println("The tool will:");
        System.out.println("- Fetch the Figma design as an image");
        System.out.println("- Capture a screenshot of the HTML page");
        System.out.println("- Compare the images pixel-by-pixel");
        System.out.println("- Generate a difference visualization");
        System.out.println("- Create a comprehensive HTML report");
        System.out.println("");
        System.out.println("Note: This is a demo. Actual testing requires valid Figma credentials.");
    }
}