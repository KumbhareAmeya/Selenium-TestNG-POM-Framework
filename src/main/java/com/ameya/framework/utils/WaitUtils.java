package com.ameya.framework.utils;

import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.Wait;
import org.openqa.selenium.support.ui.WebDriverWait;

/** Reusable wait helpers (EXPLICIT waits + one FLUENT wait). See WaitsDemoTest for all 3 wait types. */
public final class WaitUtils {

    private WaitUtils() { }

    /** EXPLICIT WAIT: wait until the element is visible. */
    public static WebElement waitForVisible(WebDriver driver, By by, int seconds) {
        return new WebDriverWait(driver, Duration.ofSeconds(seconds))
                .until(ExpectedConditions.visibilityOfElementLocated(by));
    }

    /** EXPLICIT WAIT: wait until the element can be clicked. */
    public static WebElement waitForClickable(WebDriver driver, By by, int seconds) {
        return new WebDriverWait(driver, Duration.ofSeconds(seconds))
                .until(ExpectedConditions.elementToBeClickable(by));
    }

    /** EXPLICIT WAIT: wait until the element is gone / hidden. */
    public static boolean waitForInvisible(WebDriver driver, By by, int seconds) {
        return new WebDriverWait(driver, Duration.ofSeconds(seconds))
                .until(ExpectedConditions.invisibilityOfElementLocated(by));
    }

    /** EXPLICIT WAIT with a custom condition: the whole page finished loading. */
    public static void waitForPageLoad(WebDriver driver, int seconds) {
        new WebDriverWait(driver, Duration.ofSeconds(seconds)).until(d ->
                "complete".equals(((JavascriptExecutor) d).executeScript("return document.readyState")));
    }

    /** FLUENT WAIT: custom polling interval + exceptions to ignore. */
    public static WebElement fluentWaitFor(WebDriver driver, By by, int timeoutSeconds, int pollingMillis) {
        Wait<WebDriver> wait = new FluentWait<WebDriver>(driver)
                .withTimeout(Duration.ofSeconds(timeoutSeconds))
                .pollingEvery(Duration.ofMillis(pollingMillis))
                .ignoring(NoSuchElementException.class)
                .withMessage("Element not found within " + timeoutSeconds + "s: " + by);
        return wait.until(d -> d.findElement(by));
    }
}
