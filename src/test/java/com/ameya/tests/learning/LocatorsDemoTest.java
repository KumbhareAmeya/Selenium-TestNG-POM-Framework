package com.ameya.tests.learning;

import static org.openqa.selenium.support.locators.RelativeLocator.with;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

import com.ameya.tests.base.BaseTest;
import com.ameya.tests.dataproviders.TestDataProvider;
import java.util.List;
import java.util.Map;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.testng.annotations.Test;

/**
 * LEARNING TOPIC: TYPES OF LOCATORS
 * Practice page: https://the-internet.herokuapp.com/login
 * Preference order (fast + stable first): id > name > css > xpath > linkText > className > tagName.
 */
public class LocatorsDemoTest extends BaseTest {

    @Test(description = "Basic locators: id, name, className, tagName")
    public void basicLocators() {
        openPractice("/login");

        WebElement username = driver().findElement(By.id("username"));        // [LOCATOR: By.id] fastest, unique
        WebElement password = driver().findElement(By.name("password"));      // [LOCATOR: By.name]
        WebElement loginBtn = driver().findElement(By.className("radius"));   // [LOCATOR: By.className] ONE class only
        WebElement heading = driver().findElement(By.tagName("h2"));          // [LOCATOR: By.tagName]

        assertTrue(username.isDisplayed());
        assertTrue(password.isDisplayed());
        assertTrue(loginBtn.isDisplayed());
        assertEquals(heading.getText(), "Login Page");

        List<WebElement> inputs = driver().findElements(By.tagName("input")); // findElements -> List (never throws)
        assertTrue(inputs.size() >= 2, "Login page has at least 2 input fields");
    }

    @Test(description = "Link locators: linkText and partialLinkText")
    public void linkLocators() {
        openPractice("/login");

        WebElement full = driver().findElement(By.linkText("Elemental Selenium"));      // [LOCATOR: By.linkText] exact text
        WebElement partial = driver().findElement(By.partialLinkText("Elemental"));     // [LOCATOR: By.partialLinkText]

        assertTrue(full.getAttribute("href").contains("elementalselenium.com"));
        assertEquals(full, partial);
    }

    @Test(description = "CSS selector variants")
    public void cssSelectorVariants() {
        openPractice("/login");

        driver().findElement(By.cssSelector("input#username"));                 // [CSS: tag#id]
        driver().findElement(By.cssSelector("button.radius"));                  // [CSS: tag.class]
        driver().findElement(By.cssSelector("input[name='password']"));         // [CSS: [attribute='value']]
        driver().findElement(By.cssSelector("input[id^='user']"));              // [CSS: ^= starts-with]
        driver().findElement(By.cssSelector("input[id$='word']"));              // [CSS: $= ends-with]
        driver().findElement(By.cssSelector("input[name*='ass']"));             // [CSS: *= contains]
        WebElement child = driver().findElement(By.cssSelector("form[name='login'] input[type='text']")); // [CSS: descendant]

        assertEquals(child.getAttribute("id"), "username");
    }

    @Test(description = "XPath variants: attribute, text, contains, starts-with, and, axes, index")
    public void xpathVariants() {
        openPractice("/login");

        driver().findElement(By.xpath("//input[@id='username']"));                                 // [XPATH: relative + attribute]
        driver().findElement(By.xpath("//label[text()='Username']"));                              // [XPATH: text()]
        driver().findElement(By.xpath("//label[contains(text(),'Pass')]"));                        // [XPATH: contains()]
        driver().findElement(By.xpath("//input[starts-with(@id,'pass')]"));                        // [XPATH: starts-with()]
        driver().findElement(By.xpath("//input[@type='password' and @name='password']"));          // [XPATH: and / or]
        driver().findElement(By.xpath("//h2[normalize-space()='Login Page']"));                    // [XPATH: normalize-space()]
        WebElement second = driver().findElement(By.xpath("(//input)[2]"));                        // [XPATH: index, starts at 1]
        // [XPATH AXES: parent -> following-sibling -> child] go from the label to its input field
        WebElement viaAxes = driver().findElement(
                By.xpath("//label[@for='username']/parent::div/following-sibling::div/input"));

        assertEquals(second.getAttribute("id"), "password");
        assertEquals(viaAxes.getAttribute("id"), "username");
        // NOTE: avoid absolute XPath like /html/body/div[2]/... - it breaks on every layout change.
    }

    @Test(description = "Selenium 4 relative (friendly) locators")
    public void relativeLocators() {
        openPractice("/login");

        // [RELATIVE LOCATOR] the input that is BELOW the username field
        WebElement belowUsername = driver().findElement(with(By.tagName("input")).below(By.id("username")));
        // [RELATIVE LOCATOR] the input that is ABOVE the password field
        WebElement aboveBy = driver().findElement(with(By.tagName("input")).above(By.id("password")));

        assertEquals(belowUsername.getAttribute("id"), "password");
        assertEquals(aboveBy.getAttribute("id"), "username");
    }

    /** Data-driven: credentials and expected messages come from Excel sheet "LoginData". */
    @Test(description = "Data-driven login (Excel) using id + css locators",
          dataProvider = "loginData", dataProviderClass = TestDataProvider.class)
    public void dataDrivenLogin(Map<String, String> data) {
        openPractice("/login");

        driver().findElement(By.id("username")).sendKeys(data.get("Username"));          // [By.id]
        driver().findElement(By.id("password")).sendKeys(data.get("Password"));          // [By.id]
        driver().findElement(By.cssSelector("button.radius")).click();                   // [By.cssSelector]

        String flash = driver().findElement(By.id("flash")).getText();
        assertTrue(flash.contains(data.get("ExpectedMessage")),
                "Expected message '" + data.get("ExpectedMessage") + "' but was: " + flash);
    }
}
