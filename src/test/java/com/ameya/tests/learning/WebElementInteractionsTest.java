package com.ameya.tests.learning;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

import com.ameya.tests.base.BaseTest;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;
import org.testng.annotations.Test;

/**
 * LEARNING TOPIC: WEBELEMENT INTERACTIONS
 * click, sendKeys, clear, getText, getAttribute, getCssValue, isDisplayed / isEnabled / isSelected,
 * checkboxes, number input, and browser navigation (back / forward / refresh).
 */
public class WebElementInteractionsTest extends BaseTest {

    @Test(description = "sendKeys, getAttribute, clear")
    public void typeReadAndClear() {
        openPractice("/login");
        WebElement username = driver().findElement(By.id("username"));

        username.sendKeys("tomsmith");                                    // [INTERACTION: sendKeys]
        assertEquals(username.getAttribute("value"), "tomsmith");         // [INTERACTION: getAttribute]

        username.clear();                                                 // [INTERACTION: clear]
        assertEquals(username.getAttribute("value"), "");
    }

    @Test(description = "Element state: isDisplayed, isEnabled, tag name, CSS value, size")
    public void elementStateChecks() {
        openPractice("/login");
        WebElement button = driver().findElement(By.cssSelector("button.radius"));

        assertTrue(button.isDisplayed());                                 // [STATE: isDisplayed]
        assertTrue(button.isEnabled());                                   // [STATE: isEnabled]
        assertEquals(button.getTagName(), "button");                      // [STATE: getTagName]
        assertFalse(button.getCssValue("background-color").isEmpty());    // [STATE: getCssValue]
        assertTrue(button.getSize().getWidth() > 0);                      // [STATE: getSize]
        assertTrue(button.getText().contains("Login"));                   // [INTERACTION: getText]
    }

    @Test(description = "Checkbox: isSelected and click")
    public void checkboxes() {
        openPractice("/checkboxes");
        List<WebElement> boxes = driver().findElements(By.cssSelector("#checkboxes input[type='checkbox']"));

        WebElement first = boxes.get(0);       // starts UNchecked
        WebElement second = boxes.get(1);      // starts checked

        assertFalse(first.isSelected());                                  // [STATE: isSelected]
        first.click();                                                    // [INTERACTION: click]
        assertTrue(first.isSelected());

        assertTrue(second.isSelected());
        second.click();
        assertFalse(second.isSelected());
    }

    @Test(description = "Number input and arrow keys")
    public void numberInput() {
        openPractice("/inputs");
        WebElement number = driver().findElement(By.cssSelector("input[type='number']"));

        number.sendKeys("123");
        number.sendKeys(Keys.ARROW_UP);                                   // [INTERACTION: special keys]
        assertEquals(number.getAttribute("value"), "124");
    }

    @Test(description = "Browser navigation: click link, back, forward, refresh")
    public void browserNavigation() {
        openPractice("/");
        driver().findElement(By.linkText("Checkboxes")).click();          // [INTERACTION: click a link]
        assertTrue(driver().getCurrentUrl().endsWith("/checkboxes"));     // [NAVIGATION: getCurrentUrl]

        driver().navigate().back();                                       // [NAVIGATION: back]
        assertFalse(driver().getCurrentUrl().endsWith("/checkboxes"));

        driver().navigate().forward();                                    // [NAVIGATION: forward]
        assertTrue(driver().getCurrentUrl().endsWith("/checkboxes"));

        driver().navigate().refresh();                                    // [NAVIGATION: refresh]
        assertEquals(driver().getTitle(), "The Internet");                // [NAVIGATION: getTitle]
    }
}
