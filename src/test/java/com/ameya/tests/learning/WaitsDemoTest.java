package com.ameya.tests.learning;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.fail;

import com.ameya.tests.base.BaseTest;
import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.Wait;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.Test;

/**
 * LEARNING TOPIC: WAITS
 *  1. IMPLICIT  - one global timeout for every findElement (applies to presence only).
 *  2. EXPLICIT  - wait for ONE specific condition (visible, clickable ...). Preferred.
 *  3. FLUENT    - explicit wait with custom polling interval and ignored exceptions.
 *  Thread.sleep() is NOT a Selenium wait - it always waits the full time. Avoid it.
 * Practice pages: /dynamic_loading/1 (element hidden in DOM) and /dynamic_loading/2 (element added to DOM later).
 */
public class WaitsDemoTest extends BaseTest {

    @Test(description = "IMPLICIT wait")
    public void implicitWait() {
        // [WAIT: IMPLICIT] applies to every findElement for the life of the driver
        driver().manage().timeouts().implicitlyWait(Duration.ofSeconds(10));

        openPractice("/dynamic_loading/2");
        driver().findElement(By.cssSelector("#start button")).click();

        // The result element does not exist yet; findElement keeps retrying for up to 10 seconds
        String text = driver().findElement(By.cssSelector("#finish h4")).getText();
        assertEquals(text, "Hello World!");

        driver().manage().timeouts().implicitlyWait(Duration.ZERO);          // reset: never mix implicit + explicit waits
    }

    @Test(description = "EXPLICIT wait with ExpectedConditions")
    public void explicitWait() {
        openPractice("/dynamic_loading/1");
        driver().findElement(By.cssSelector("#start button")).click();

        // [WAIT: EXPLICIT] wait only for this condition, up to 15 seconds, then continue immediately
        WebDriverWait wait = new WebDriverWait(driver(), Duration.ofSeconds(15));
        WebElement result = wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("#finish h4")));
        assertEquals(result.getText(), "Hello World!");

        // More ExpectedConditions you should know:
        assertTrue(wait.until(ExpectedConditions.invisibilityOfElementLocated(By.id("loading"))));   // element gone
        assertTrue(wait.until(ExpectedConditions.urlContains("dynamic_loading")));                    // URL check
        assertTrue(wait.until(ExpectedConditions.titleContains("The Internet")));                     // title check
        // elementToBeClickable(by), presenceOfElementLocated(by), alertIsPresent(), numberOfWindowsToBe(n) ...
    }

    @Test(description = "EXPLICIT wait times out when the condition is never met")
    public void explicitWaitTimeout() {
        openPractice("/login");
        WebDriverWait shortWait = new WebDriverWait(driver(), Duration.ofSeconds(2));

        try {
            shortWait.until(ExpectedConditions.visibilityOfElementLocated(By.id("does-not-exist")));
            fail("Expected a TimeoutException");
        } catch (TimeoutException expected) {
            // [WAIT: EXPLICIT] a failed explicit wait throws TimeoutException (a failed findElement throws NoSuchElementException)
            assertTrue(expected.getMessage().contains("does-not-exist"));
        }
    }

    @Test(description = "FLUENT wait")
    public void fluentWait() {
        openPractice("/dynamic_loading/2");
        driver().findElement(By.cssSelector("#start button")).click();

        // [WAIT: FLUENT] custom timeout + custom polling + exceptions to ignore + custom message
        Wait<WebDriver> wait = new FluentWait<WebDriver>(driver())
                .withTimeout(Duration.ofSeconds(20))                         // maximum wait
                .pollingEvery(Duration.ofMillis(500))                        // check every 500 ms
                .ignoring(NoSuchElementException.class)                      // keep polling while element is missing
                .withMessage("Result text did not appear in 20 seconds");

        WebElement result = wait.until(d -> d.findElement(By.cssSelector("#finish h4")));
        assertEquals(result.getText(), "Hello World!");
    }

    @Test(description = "Page load timeout and script timeout")
    public void pageLoadAndScriptTimeouts() {
        // [WAIT: PAGE LOAD] driver.get() fails with TimeoutException if the page takes longer than this
        driver().manage().timeouts().pageLoadTimeout(Duration.ofSeconds(60));
        // [WAIT: SCRIPT] max time for executeAsyncScript
        driver().manage().timeouts().scriptTimeout(Duration.ofSeconds(30));

        openPractice("/");
        assertEquals(driver().getTitle(), "The Internet");
    }
}
