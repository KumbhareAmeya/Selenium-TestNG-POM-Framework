package com.ameya.tests.learning;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

import com.ameya.tests.base.BaseTest;
import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.WindowType;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.Test;

/**
 * LEARNING TOPIC: MULTIPLE WINDOWS / TABS
 * Every window or tab has a unique handle (a String id).
 * getWindowHandle() = current window, getWindowHandles() = all windows, switchTo().window(handle) = move.
 */
public class WindowHandlingTest extends BaseTest {

    @Test(description = "Link opens a new window; switch, verify, close, switch back")
    public void switchToNewWindow() {
        openPractice("/windows");
        String parent = driver().getWindowHandle();                          // [WINDOW: handle of the current window]

        driver().findElement(By.linkText("Click Here")).click();             // opens a second window

        new WebDriverWait(driver(), Duration.ofSeconds(10))
                .until(ExpectedConditions.numberOfWindowsToBe(2));           // EXPLICIT wait for the new window

        for (String handle : driver().getWindowHandles()) {                  // [WINDOW: all handles]
            if (!handle.equals(parent)) {
                driver().switchTo().window(handle);                          // [WINDOW: switch to the child]
                break;
            }
        }
        assertEquals(driver().findElement(By.tagName("h3")).getText(), "New Window");

        driver().close();                                                    // close() = current window only (quit() = all)
        driver().switchTo().window(parent);                                  // go back to the parent
        assertTrue(driver().getCurrentUrl().endsWith("/windows"));
    }

    @Test(description = "Open a new tab with Selenium 4 and switch back")
    public void openNewTabProgrammatically() {
        openPractice("/");
        String parent = driver().getWindowHandle();

        driver().switchTo().newWindow(WindowType.TAB);                       // [WINDOW: Selenium 4 new tab, focus moves to it]
        driver().get("https://the-internet.herokuapp.com/login");
        assertEquals(driver().getWindowHandles().size(), 2);

        driver().close();
        driver().switchTo().window(parent);
        assertEquals(driver().getTitle(), "The Internet");
    }
}
