package com.project.config;

import java.io.File;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.Date;

import com.microsoft.playwright.Page;
import com.project.base.DriverFactory;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.MediaEntityModelProvider;

public class CaptureScreenshot extends DriverFactory {
    private static final String SCREENSHOT_DIR = "Screenshots";

    /**
     * Capture screenshot during execution and save it at destination path.
     *
     * @return Absolute file path of screenshot
     */
    public static String capture() {
        Page page = getPage();
        String filePath = "";
        try {
            // Create folder if it doesn't exist
            File screenshotFolder = new File(SCREENSHOT_DIR);
            if (!screenshotFolder.exists()) {
                screenshotFolder.mkdirs();
            }

            // Add timestamp for uniqueness
            String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
            String finalFileName = "Screenshot_" + timestamp + ".png";

            // Absolute path (important for ExtentReport)
            File destinationFile = new File(screenshotFolder, finalFileName);

            // Save screenshot
            page.screenshot(new Page.ScreenshotOptions()
                    .setPath(destinationFile.toPath())
                    .setFullPage(false));

            filePath = destinationFile.getAbsolutePath();
            System.out.println("Screenshot saved at: " + filePath);

        } catch (Exception e) {
            System.out.println("Failed to capture screenshot: " + e.getMessage());
        }
        return filePath;
    }

    /**
     * Capture screenshot along with highlighted locator during execution and save it at destination path.
     *
     * @return Absolute file path of screenshot
     */
    public static String captureWithHighlight(String locator) {
        Page page = getPage();
        String filePath = "";
        try {
            // Create folder if it doesn't exist
            File screenshotFolder = new File(SCREENSHOT_DIR);
            if (!screenshotFolder.exists()) {
                screenshotFolder.mkdirs();
            }

            // Add timestamp for uniqueness
            String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
            String finalFileName = "Screenshot_" + timestamp + ".png";

            // Highlight element with red border using JS
            page.locator(locator).scrollIntoViewIfNeeded();
            page.locator(locator).evaluate("element => element.style.border='3px solid red'");

            // Absolute path (important for ExtentReport)
            File destinationFile = new File(screenshotFolder, finalFileName);

            // Save screenshot
            page.screenshot(new Page.ScreenshotOptions()
                    .setPath(destinationFile.toPath())
                    .setFullPage(false));

            filePath = destinationFile.getAbsolutePath();
            System.out.println("Screenshot saved at: " + filePath);

        } catch (Exception e) {
            System.out.println("Failed to capture screenshot: " + e.getMessage());
        }
        return filePath;
    }

    /**
     * Create MediaEntity from file path for Extent Report
     */
    public static MediaEntityModelProvider createMediaEntity(String filePath, String title) {
        try {
            return MediaEntityBuilder.createScreenCaptureFromPath(filePath, title).build();
        } catch (Exception e) {
            System.out.println("Failed to create MediaEntity: " + e.getMessage());
            return null;
        }
    }
}