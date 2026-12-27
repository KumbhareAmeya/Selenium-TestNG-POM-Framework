package com.ameya.framework.utils;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

public final class ScreenshotUtils {

    private ScreenshotUtils() { }

    /** Screenshot as a Base64 string (embedded straight into the Extent report). */
    public static String asBase64(WebDriver driver) {
        return ((TakesScreenshot) driver).getScreenshotAs(OutputType.BASE64);
    }

    /** Screenshot saved as a PNG under target/screenshots/. Returns the file path. */
    public static String saveToFile(WebDriver driver, String testName) {
        File source = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
        String safeName = testName.replaceAll("[^a-zA-Z0-9-_]", "_");
        Path target = Paths.get("target", "screenshots", safeName + "_" + System.currentTimeMillis() + ".png");
        try {
            Files.createDirectories(target.getParent());
            Files.copy(source.toPath(), target, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new IllegalStateException("Could not save screenshot", e);
        }
        return target.toString();
    }
}
