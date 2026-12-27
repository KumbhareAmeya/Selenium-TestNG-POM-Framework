package com.ameya.framework.pages;

import com.ameya.framework.config.ConfigReader;
import java.time.Duration;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.SkipException;

/**
 * PAGE OBJECT MODEL (POM) - parent of every page class.
 * Holds the driver and the reusable "actions": click, type, hover, read text, wait.
 * Page classes contain locators + page behaviour; test classes contain only steps + assertions.
 */
public abstract class BasePage {

    protected final WebDriver driver;
    protected final WebDriverWait wait;      // EXPLICIT wait, timeout from config.properties
    protected final Actions actions;         // mouse / keyboard actions
    protected final JavascriptExecutor js;   // JavaScript executor

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(ConfigReader.getInt("explicit.wait.seconds")));
        this.actions = new Actions(driver);
        this.js = (JavascriptExecutor) driver;
    }

    /** EXPLICIT WAIT: visible element. */
    protected WebElement find(By by) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(by));
    }

    /** WebElement interaction: click (waits until clickable first). */
    protected void click(By by) {
        wait.until(ExpectedConditions.elementToBeClickable(by)).click();
    }

    /** WebElement interaction: clear + sendKeys. */
    protected void type(By by, String text) {
        WebElement element = find(by);
        element.clear();
        element.sendKeys(text);
    }

    /** WebElement interaction: getText. */
    protected String getText(By by) {
        return find(by).getText().trim();
    }

    /** Mouse interaction: mouse-hover using the Actions class. */
    protected void hover(By by) {
        actions.moveToElement(find(by)).perform();
    }

    /** JavaScript executor: scroll an element into the middle of the screen. */
    protected void scrollIntoView(WebElement element) {
        js.executeScript("arguments[0].scrollIntoView({block:'center'});", element);
    }

    /** True if the element exists and is displayed right now (no waiting). */
    protected boolean isDisplayedNow(By by) {
        List<WebElement> elements = driver.findElements(by);
        return !elements.isEmpty() && elements.get(0).isDisplayed();
    }

    /** True if the element becomes visible within the explicit-wait time. */
    protected boolean isVisibleWithinWait(By by) {
        try {
            find(by);
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    /** True if ANY of the fallback locators finds a displayed element. */
    protected boolean isAnyDisplayed(List<By> locators) {
        for (By by : locators) {
            if (isDisplayedNow(by)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Returns the first non-blank textContent from a list of fallback locators.
     * textContent is used (not getText) because Amazon hides price text with CSS (class a-offscreen).
     */
    protected String firstNonBlankText(List<By> locators) {
        for (By by : locators) {
            for (WebElement element : driver.findElements(by)) {
                String text = element.getAttribute("textContent");
                if (text != null && !text.isBlank()) {
                    return text.trim();
                }
            }
        }
        return "";
    }

    public String getPageTitle() {
        return driver.getTitle();
    }

    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    /** If Amazon shows its bot check (CAPTCHA), skip the test instead of reporting a false failure. */
    protected void failIfCaptcha() {
        String title = driver.getTitle() == null ? "" : driver.getTitle().toLowerCase();
        String url = driver.getCurrentUrl();
        String source = driver.getPageSource();
        boolean captcha = title.contains("robot check")
                || url.contains("validateCaptcha")
                || source.contains("Enter the characters you see below")
                || source.contains("Type the characters you see in this image");
        if (captcha) {
            throw new SkipException("Amazon displayed a CAPTCHA / bot check. "
                    + "Solve it manually in a headed run, wait a while, or try later.");
        }
    }
}
