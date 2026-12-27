package com.ameya.tests.learning;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertNotNull;

import com.ameya.tests.base.BaseTest;
import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.Test;

/**
 * LEARNING TOPIC: iFRAME / FRAME HANDLING
 * Elements inside a frame can NOT be found until you switch into that frame.
 * switchTo().frame(...)        -> go into a frame (by name/id, index or WebElement)
 * switchTo().parentFrame()     -> go up one level
 * switchTo().defaultContent()  -> go back to the main page
 */
public class IFrameHandlingTest extends BaseTest {

    @Test(description = "Nested frames: switch by name/id, parentFrame and defaultContent")
    public void nestedFramesByNameOrId() {
        openPractice("/nested_frames");

        driver().switchTo().frame("frame-top");                              // [IFRAME: switch by name or id]
        driver().switchTo().frame("frame-middle");                           // frame inside a frame
        assertEquals(driver().findElement(By.id("content")).getText(), "MIDDLE");

        driver().switchTo().parentFrame();                                   // [IFRAME: back to the parent (top) frame]
        driver().switchTo().frame("frame-left");
        assertEquals(driver().findElement(By.tagName("body")).getText().trim(), "LEFT");

        driver().switchTo().defaultContent();                                // [IFRAME: back to the main page]
        driver().switchTo().frame("frame-bottom");
        assertEquals(driver().findElement(By.tagName("body")).getText().trim(), "BOTTOM");
    }

    @Test(description = "Switch to a frame by index")
    public void switchByIndex() {
        openPractice("/nested_frames");

        driver().switchTo().frame(1);                                        // [IFRAME: switch by index, starts at 0] 1 = bottom frame
        assertEquals(driver().findElement(By.tagName("body")).getText().trim(), "BOTTOM");
    }

    @Test(description = "Switch to a frame using a WebElement")
    public void switchByWebElement() {
        openPractice("/nested_frames");
        WebElement topFrame = driver().findElement(By.name("frame-top"));

        driver().switchTo().frame(topFrame);                                 // [IFRAME: switch by WebElement]
        driver().switchTo().frame(driver().findElement(By.name("frame-right")));
        assertEquals(driver().findElement(By.tagName("body")).getText().trim(), "RIGHT");
    }

    @Test(description = "Real <iframe> tag with explicit wait for the frame")
    public void realIframeWithWait() {
        openPractice("/iframe");

        // [IFRAME + EXPLICIT WAIT] wait until the iframe is available AND switch into it in one step
        new WebDriverWait(driver(), Duration.ofSeconds(15))
                .until(ExpectedConditions.frameToBeAvailableAndSwitchToIt(By.id("mce_0_ifr")));

        WebElement editorBody = driver().findElement(By.id("tinymce"));
        assertNotNull(editorBody.getText());                                 // the editor text lives INSIDE the iframe

        driver().switchTo().defaultContent();                                // must leave the frame to use the main page again
        assertEquals(driver().findElement(By.tagName("h3")).getText().isEmpty(), false);
    }
}
