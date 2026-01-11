package com.weavers.vrt.browser;
//package com.yourcompany.vrt.browser;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class ScreenshotCapturer {

    public BufferedImage capture(String url, int width, int height) {
        WebDriverManager.chromedriver().setup();

        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless=new");
        options.addArguments("--disable-gpu");
        options.addArguments("--no-sandbox");
        options.addArguments("--hide-scrollbars"); // cleaner screenshots

        WebDriver driver = null;
        try {
            driver = new ChromeDriver(options);

            // Set window size to match Figma frame EXACTLY
            driver.manage().window().setSize(new Dimension(width, height));

            driver.get(url);

            // Optional: wait for content to load
            Thread.sleep(2000);

            File screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            return ImageIO.read(screenshot);

        } catch (Exception e) {
            if (e instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
            throw new RuntimeException("Failed to capture full-page screenshot", e);
        } finally {
            if (driver != null) {
                driver.quit();
            }
        }
    }
}