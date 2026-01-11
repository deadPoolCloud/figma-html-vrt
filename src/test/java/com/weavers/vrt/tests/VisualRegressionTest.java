package com.weavers.vrt.tests;
//package com. yourcompany.vrt.tests;

import com.weavers.vrt.browser.ScreenshotCapturer;
import com.weavers.vrt.client.FigmaApiClient;
import com.weavers.vrt.comparator.ImageComparator;
import com.weavers.vrt.config.VrtConfig;
import com.weavers.vrt.util.FileUtils;
import io.qameta.allure.*;
import org.junit.Before;
import org.junit.Test;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;

public class VisualRegressionTest {

    private static final String FIGMA_FILE_KEY = "kaDcp2VTNV8RLOG58l3bwO";
    private static final String FIGMA_NODE_ID = "68:108";     // Full Home Page frame
    private static final String HTML_URL = "https://zolanah-new-weavers.webflow.io/";
    private static final int VIEWPORT_WIDTH = 1440;
    private static final int VIEWPORT_HEIGHT = 6587;          // ← Full height!

    private File baselineFile;
    private File currentFile;
    private File diffFile;

    @Before
    public void setup() {
        String testName = "home";
        baselineFile = new File(VrtConfig.BASELINE_DIR, testName + ".png");
        currentFile = new File(VrtConfig.CURRENT_DIR, testName + ".png");
        diffFile = new File(VrtConfig.DIFF_DIR, testName + ".diff.png");
    }

    @Test
    @Description("Compare Figma design vs HTML implementation")
    @Story("Visual Regression")
    @Owner("QA Team")
    @Severity(SeverityLevel.CRITICAL)
    public void verifyFigmaVsHtmlMatch() throws Exception {
        String figmaToken = System.getenv("FIGMA_TOKEN");
        if (figmaToken == null || figmaToken.isEmpty()) {
            throw new IllegalStateException("Environment variable 'FIGMA_TOKEN' is required");
        }
        if (!baselineFile.exists()) {
            Allure.step("Fetch baseline from Figma", () -> {
                FigmaApiClient client = new FigmaApiClient(figmaToken);
                BufferedImage img = client.downloadImage(FIGMA_FILE_KEY, FIGMA_NODE_ID);
                FileUtils.createDirectoriesIfNeeded(baselineFile);
                ImageIO.write(img, "png", baselineFile);
            });
        }

        attachScreenshot(baselineFile, "Figma Baseline");

        Allure.step("Capture HTML screenshot", () -> {
            ScreenshotCapturer capturer = new ScreenshotCapturer();
            BufferedImage htmlImg = capturer.capture(HTML_URL, VIEWPORT_WIDTH, VIEWPORT_HEIGHT);
            FileUtils.createDirectoriesIfNeeded(currentFile);
            ImageIO.write(htmlImg, "png", currentFile);
        });

        attachScreenshot(currentFile, "HTML Implementation");

        BufferedImage baselineImg = ImageIO.read(baselineFile);
        BufferedImage currentImg = ImageIO.read(currentFile);

        ImageComparator.ComparisonResult result = new ImageComparator().compare(baselineImg, currentImg);

        if (result.mismatchedPixels > 0) {
            FileUtils.createDirectoriesIfNeeded(diffFile);
            ImageIO.write(result.diffImage, "png", diffFile);
            attachScreenshot(diffFile, "Visual Diff (Red = Mismatch)");
            throw new AssertionError("Visual regression: " + result.mismatchedPixels + " pixels differ");
        }
    }

    private void attachScreenshot(File file, String description) {
        if (file.exists()) {
            try (InputStream is = Files.newInputStream(file.toPath())) {
                Allure.addAttachment(description, "image/png", is, ".png");
            } catch (IOException e) {
                throw new RuntimeException("Failed to attach screenshot", e);
            }
        }
    }

}