package com.rewriteai.report;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

/**
 * Saves a screenshot next to the report.
 *
 * <p>Returns a path relative to the report's folder, which is what Extent needs to
 * show the picture inside the report.</p>
 */
public final class ScreenshotUtils {

    private static final String REPORT_FOLDER = "target/extent-report";
    private static final String SCREENSHOT_FOLDER = "screenshots";

    private ScreenshotUtils() {
    }

    public static String capture(WebDriver driver, String testName) throws IOException {
        File folder = new File(REPORT_FOLDER, SCREENSHOT_FOLDER);
        if (!folder.exists() && !folder.mkdirs()) {
            throw new IOException("Could not create screenshot folder " + folder.getAbsolutePath());
        }
        String fileName = testName + "_" + System.currentTimeMillis() + ".png";
        File source = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
        Path destination = new File(folder, fileName).toPath();
        Files.copy(source.toPath(), destination, StandardCopyOption.REPLACE_EXISTING);
        return SCREENSHOT_FOLDER + "/" + fileName;
    }
}
