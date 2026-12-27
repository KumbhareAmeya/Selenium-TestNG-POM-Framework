package com.ameya.tests.learning;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;

import com.ameya.tests.base.BaseTest;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;
import org.testng.annotations.Test;

/**
 * LEARNING TOPIC: DROPDOWN (<select>) HANDLING with the Select class.
 * Works ONLY for real <select> tags. Custom (div/ul based) dropdowns are handled with normal clicks.
 */
public class DropdownHandlingTest extends BaseTest {

    @Test(description = "Select by visible text, value and index")
    public void selectOptions() {
        openPractice("/dropdown");
        Select dropdown = new Select(driver().findElement(By.id("dropdown")));   // [SELECT class]

        dropdown.selectByVisibleText("Option 1");                                // [SELECT: by visible text]
        assertEquals(dropdown.getFirstSelectedOption().getText(), "Option 1");

        dropdown.selectByValue("2");                                             // [SELECT: by value attribute]
        assertEquals(dropdown.getFirstSelectedOption().getText(), "Option 2");

        dropdown.selectByIndex(1);                                               // [SELECT: by index, starts at 0]
        assertEquals(dropdown.getFirstSelectedOption().getText(), "Option 1");
    }

    @Test(description = "Read all options and check multi-select support")
    public void readOptions() {
        openPractice("/dropdown");
        Select dropdown = new Select(driver().findElement(By.id("dropdown")));

        assertEquals(dropdown.getOptions().size(), 3);                           // [SELECT: getOptions]
        assertFalse(dropdown.isMultiple());                                      // [SELECT: isMultiple]
        for (WebElement option : dropdown.getOptions()) {
            System.out.println("Dropdown option: " + option.getText());
        }
    }
}
