package com.ameya.tests.learning;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

import com.ameya.tests.base.BaseTest;
import java.time.Duration;
import java.util.List;
import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.Test;

/**
 * LEARNING TOPIC: MOUSE & KEYBOARD ACTIONS (Actions class)
 * mouse-hover (moveToElement), right-click (contextClick), keyboard keys, slider with arrow keys.
 * Always finish an Actions chain with .perform().
 */
public class MouseAndKeyboardActionsTest extends BaseTest {

    @Test(description = "Mouse hover reveals hidden captions")
    public void mouseHover() {
        openPractice("/hovers");
        List<WebElement> figures = driver().findElements(By.cssSelector("div.figure"));

        // [MOUSE: moveToElement = hover] the caption is hidden until the mouse is over the image
        new Actions(driver()).moveToElement(figures.get(0)).perform();

        WebElement caption = new WebDriverWait(driver(), Duration.ofSeconds(10))
                .until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".figcaption h5")));
        assertEquals(caption.getText(), "name: user1");
    }

    @Test(description = "Right click (context click) opens a JS alert")
    public void rightClick() {
        openPractice("/context_menu");
        WebElement hotSpot = driver().findElement(By.id("hot-spot"));

        new Actions(driver()).contextClick(hotSpot).perform();               // [MOUSE: right click]

        Alert alert = new WebDriverWait(driver(), Duration.ofSeconds(10)).until(ExpectedConditions.alertIsPresent());
        assertEquals(alert.getText(), "You selected a context menu");
        alert.accept();
    }

    @Test(description = "Keyboard keys with Actions")
    public void keyboardKeys() {
        openPractice("/key_presses");
        driver().findElement(By.id("target")).click();                       // focus the input first

        new Actions(driver()).sendKeys(Keys.ENTER).perform();                // [KEYBOARD: press a key]

        assertEquals(driver().findElement(By.id("result")).getText(), "You entered: ENTER");
    }

    @Test(description = "Slider moved with arrow keys; click-and-hold shown in a chain")
    public void sliderWithArrowKeys() {
        openPractice("/horizontal_slider");
        WebElement slider = driver().findElement(By.cssSelector("input[type='range']"));

        for (int i = 0; i < 4; i++) {
            slider.sendKeys(Keys.ARROW_RIGHT);                               // each press moves by step 0.5
        }
        assertEquals(driver().findElement(By.id("range")).getText(), "2");

        // [MOUSE: chained actions] click-and-hold, move by offset, release (shown for learning)
        new Actions(driver()).clickAndHold(slider).moveByOffset(30, 0).release().perform();
        assertTrue(Double.parseDouble(driver().findElement(By.id("range")).getText()) >= 0);
    }
}
