package com.ameya.tests.learning;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

import com.ameya.framework.config.ConfigReader;
import com.ameya.tests.base.BaseTest;
import java.time.Duration;
import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.Test;

/**
 * LEARNING TOPIC: ALERTS & POP-UPS
 * JavaScript alerts are NOT part of the page HTML, so they cannot be found with locators.
 * Use driver.switchTo().alert():  accept() = OK,  dismiss() = Cancel,  getText(),  sendKeys().
 * Practice page: /javascript_alerts
 */
public class AlertsPopupTest extends BaseTest {

    private Alert waitForAlert() {
        // EXPLICIT wait until an alert is present, then switch to it
        return new WebDriverWait(driver(), Duration.ofSeconds(10)).until(ExpectedConditions.alertIsPresent());
    }

    private String result() {
        return driver().findElement(By.id("result")).getText();
    }

    @Test(description = "Simple alert: OK only")
    public void simpleAlert() {
        openPractice("/javascript_alerts");
        driver().findElement(By.cssSelector("button[onclick='jsAlert()']")).click();

        Alert alert = waitForAlert();                                        // [ALERT: simple]
        assertEquals(alert.getText(), "I am a JS Alert");                    // read the alert text
        alert.accept();                                                      // click OK

        assertEquals(result(), "You successfully clicked an alert");
    }

    @Test(description = "Confirmation alert: accept and dismiss")
    public void confirmAlert() {
        openPractice("/javascript_alerts");

        driver().findElement(By.cssSelector("button[onclick='jsConfirm()']")).click();
        waitForAlert().accept();                                             // [ALERT: confirm -> OK]
        assertEquals(result(), "You clicked: Ok");

        driver().findElement(By.cssSelector("button[onclick='jsConfirm()']")).click();
        waitForAlert().dismiss();                                            // [ALERT: confirm -> Cancel]
        assertEquals(result(), "You clicked: Cancel");
    }

    @Test(description = "Prompt alert: type text then accept")
    public void promptAlert() {
        openPractice("/javascript_alerts");
        driver().findElement(By.cssSelector("button[onclick='jsPrompt()']")).click();

        Alert alert = waitForAlert();                                        // [ALERT: prompt]
        alert.sendKeys("Hello Selenium");                                    // type into the prompt box
        alert.accept();

        assertEquals(result(), "You entered: Hello Selenium");
    }

    @Test(description = "Browser authentication pop-up handled through the URL")
    public void basicAuthPopup() {
        // [POP-UP: HTTP basic auth] the browser dialog is not an alert; pass the credentials inside the URL
        String url = ConfigReader.get("practice.base.url").replace("https://", "https://admin:admin@") + "/basic_auth";
        driver().get(url);

        String message = driver().findElement(By.cssSelector("div.example p")).getText();
        assertTrue(message.contains("Congratulations"), "Unexpected page text: " + message);
    }
}
