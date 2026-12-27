package com.ameya.tests.learning;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

import com.ameya.framework.utils.WaitUtils;
import com.ameya.tests.base.BaseTest;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.testng.annotations.Test;

/**
 * LEARNING TOPIC: JAVASCRIPT EXECUTOR
 * Use it when the normal Selenium call fails: scrolling, hidden or overlapped elements, setting values,
 * reading page info. Prefer normal Selenium actions first and use JS as a fallback.
 */
public class JavaScriptExecutorTest extends BaseTest {

    private JavascriptExecutor js() {
        return (JavascriptExecutor) driver();                                // [JS EXECUTOR] cast the driver
    }

    @Test(description = "Scroll to the bottom and scroll an element into view")
    public void scrolling() {
        openPractice("/large");
        WaitUtils.waitForPageLoad(driver(), 15);                             // EXPLICIT wait: document.readyState == complete

        js().executeScript("window.scrollTo(0, document.body.scrollHeight);");   // [JS: scroll to bottom]
        double scrolled = ((Number) js().executeScript("return window.pageYOffset;")).doubleValue();
        assertTrue(scrolled > 0, "Page should be scrolled down");

        WebElement footer = driver().findElement(By.id("page-footer"));
        js().executeScript("arguments[0].scrollIntoView(true);", footer);        // [JS: scroll an element into view]
        assertTrue(footer.isDisplayed());
    }

    @Test(description = "Read page info with JS")
    public void readPageInfo() {
        openPractice("/");
        String title = (String) js().executeScript("return document.title;");    // [JS: read value]
        assertEquals(title, "The Internet");
    }

    @Test(description = "Set a value and click with JS, highlight an element")
    public void setValueClickAndHighlight() {
        openPractice("/login");
        WebElement username = driver().findElement(By.id("username"));

        js().executeScript("arguments[0].value='tomsmith';", username);          // [JS: set input value]
        assertEquals(username.getAttribute("value"), "tomsmith");

        js().executeScript("arguments[0].style.border='3px solid red';", username);   // [JS: highlight element]
        assertTrue(username.getAttribute("style").contains("border"));

        WebElement link = driver().findElement(By.linkText("Elemental Selenium"));
        assertTrue(link.isDisplayed());

        openPractice("/");
        WebElement abTest = driver().findElement(By.linkText("A/B Testing"));
        js().executeScript("arguments[0].click();", abTest);                     // [JS: click when a normal click is blocked]
        assertTrue(driver().getCurrentUrl().contains("abtest"));
    }
}
