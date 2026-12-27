package com.ameya.framework.listeners;

import com.ameya.framework.driver.DriverFactory;
import com.ameya.framework.utils.ExtentManager;
import com.ameya.framework.utils.ScreenshotUtils;
import java.util.Arrays;
import org.openqa.selenium.WebDriver;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

/** Hooks into TestNG: writes the Extent report and attaches a screenshot when a test fails. */
public class TestListener implements ITestListener {

    @Override
    public void onTestStart(ITestResult result) {
        String name = result.getMethod().getMethodName();
        String description = result.getMethod().getDescription();
        StringBuilder title = new StringBuilder(name);
        if (description != null && !description.isBlank()) {
            title.append(" - ").append(description);
        }
        if (result.getParameters().length > 0) {
            title.append(" ").append(Arrays.toString(result.getParameters()));
        }
        ExtentManager.startTest(title.toString());
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        ExtentManager.getTest().pass("Test passed");
    }

    @Override
    public void onTestFailure(ITestResult result) {
        ExtentManager.getTest().fail(result.getThrowable());
        WebDriver driver = DriverFactory.getDriver();
        if (driver != null) {
            try {
                ExtentManager.getTest().addScreenCaptureFromBase64String(
                        ScreenshotUtils.asBase64(driver), "Failure screenshot");
                ScreenshotUtils.saveToFile(driver, result.getMethod().getMethodName());
            } catch (Exception e) {
                ExtentManager.getTest().warning("Could not capture screenshot: " + e.getMessage());
            }
        }
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        String reason = result.getThrowable() != null ? result.getThrowable().getMessage() : "Skipped";
        ExtentManager.getTest().skip(reason);
    }

    @Override
    public void onFinish(ITestContext context) {
        ExtentManager.flush();
    }
}
