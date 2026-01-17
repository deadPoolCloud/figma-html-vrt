package com.weavers.vrt.selenium;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;

/**
 * Service class for capturing screenshots of web pages using Selenium WebDriver
 */
public class ScreenshotService {
    
    public enum BrowserType {
        CHROME,
        FIREFOX
    }
    
    public enum ViewportSize {
        DESKTOP(1920, 1080),
        TABLET(768, 1024),
        MOBILE(375, 667);
        
        private final int width;
        private final int height;
        
        ViewportSize(int width, int height) {
            this.width = width;
            this.height = height;
        }
        
        public int getWidth() { return width; }
        public int getHeight() { return height; }
    }
    
    /**
     * Capture a full page screenshot of the given URL
     *
     * @param url The URL to capture
     * @param outputPath Path where the screenshot will be saved
     * @param viewportSize Desired viewport size
     * @param browserType Browser to use for capturing
     * @throws IOException If there's an error saving the screenshot
     */
    public void captureFullPageScreenshot(String url, String outputPath, ViewportSize viewportSize, BrowserType browserType) throws IOException {
        WebDriver driver = null;
        
        try {
            // Setup WebDriver based on browser type
            switch (browserType) {
                case CHROME:
                    WebDriverManager.chromedriver().setup();
                    ChromeOptions chromeOptions = new ChromeOptions();
                    chromeOptions.addArguments("--headless");
                    chromeOptions.addArguments("--no-sandbox");
                    chromeOptions.addArguments("--disable-dev-shm-usage");
                    chromeOptions.addArguments("--disable-gpu");
                    chromeOptions.addArguments("--window-size=" + viewportSize.getWidth() + "," + viewportSize.getHeight());
                    driver = new ChromeDriver(chromeOptions);
                    break;
                    
                case FIREFOX:
                    WebDriverManager.firefoxdriver().setup();
                    FirefoxOptions firefoxOptions = new FirefoxOptions();
                    firefoxOptions.addArguments("--headless");
                    driver = new FirefoxDriver(firefoxOptions);
                    driver.manage().window().setSize(new Dimension(viewportSize.getWidth(), viewportSize.getHeight()));
                    break;
            }
            
            // Navigate to the URL
            driver.get(url);
            
            // Wait for page to load
            Thread.sleep(3000);
            
            // Take screenshot
            TakesScreenshot takesScreenshot = (TakesScreenshot) driver;
            byte[] screenshotBytes = takesScreenshot.getScreenshotAs(OutputType.BYTES);
            
            // Convert to BufferedImage and save
            BufferedImage bufferedImage = ImageIO.read(new ByteArrayInputStream(screenshotBytes));
            ImageIO.write(bufferedImage, "PNG", new File(outputPath));
            
        } catch (InterruptedException e) {
            throw new IOException("Interrupted while waiting for page to load", e);
        } finally {
            if (driver != null) {
                driver.quit();
            }
        }
    }
    
    /**
     * Capture a screenshot with custom dimensions
     */
    public void captureScreenshotWithDimensions(String url, String outputPath, int width, int height, BrowserType browserType) throws IOException {
        WebDriver driver = null;
        
        try {
            switch (browserType) {
                case CHROME:
                    WebDriverManager.chromedriver().setup();
                    ChromeOptions chromeOptions = new ChromeOptions();
                    chromeOptions.addArguments("--headless");
                    chromeOptions.addArguments("--no-sandbox");
                    chromeOptions.addArguments("--disable-dev-shm-usage");
                    chromeOptions.addArguments("--disable-gpu");
                    chromeOptions.addArguments("--window-size=" + width + "," + height);
                    driver = new ChromeDriver(chromeOptions);
                    break;
                    
                case FIREFOX:
                    WebDriverManager.firefoxdriver().setup();
                    FirefoxOptions firefoxOptions = new FirefoxOptions();
                    firefoxOptions.addArguments("--headless");
                    driver = new FirefoxDriver(firefoxOptions);
                    driver.manage().window().setSize(new Dimension(width, height));
                    break;
            }
            
            driver.get(url);
            Thread.sleep(3000);
            
            TakesScreenshot takesScreenshot = (TakesScreenshot) driver;
            byte[] screenshotBytes = takesScreenshot.getScreenshotAs(OutputType.BYTES);
            
            BufferedImage bufferedImage = ImageIO.read(new ByteArrayInputStream(screenshotBytes));
            ImageIO.write(bufferedImage, "PNG", new File(outputPath));
            
        } catch (InterruptedException e) {
            throw new IOException("Interrupted while waiting for page to load", e);
        } finally {
            if (driver != null) {
                driver.quit();
            }
        }
    }
}