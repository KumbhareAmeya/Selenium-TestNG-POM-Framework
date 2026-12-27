package com.ameya.tests.learning;

import static org.testng.Assert.assertEquals;

import com.ameya.tests.base.BaseTest;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.openqa.selenium.By;
import org.testng.annotations.Test;

/**
 * LEARNING TOPIC: FILE UPLOAD
 * Do NOT click the "Choose File" button (it opens an OS dialog Selenium cannot control).
 * Send the absolute file path straight to the <input type="file"> element with sendKeys().
 */
public class FileUploadHandlingTest extends BaseTest {

    @Test(description = "Upload a temporary file with sendKeys")
    public void uploadFile() throws IOException {
        Path folder = Files.createTempDirectory("upload-demo");
        Path file = Files.writeString(folder.resolve("upload-demo.txt"), "Hello from Selenium");

        openPractice("/upload");
        driver().findElement(By.id("file-upload")).sendKeys(file.toAbsolutePath().toString()); // [UPLOAD: sendKeys(path)]
        driver().findElement(By.id("file-submit")).click();

        assertEquals(driver().findElement(By.id("uploaded-files")).getText(), "upload-demo.txt");
    }
}
