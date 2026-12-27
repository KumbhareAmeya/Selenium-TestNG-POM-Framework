package com.ameya.tests.base;

import com.ameya.framework.config.ConfigReader;
import com.ameya.framework.driver.DriverFactory;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

/**
 * Parent of every test class.
 * @BeforeMethod starts a fresh browser, @AfterMethod always closes it (even when the test fails).
 */
public abstract class BaseTest {

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        DriverFactory.initDriver();
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        DriverFactory.quitDriver();
    }

    protected WebDriver driver() {
        return DriverFactory.getDriver();
    }

    /** Opens a page of the public practice site (URL comes from config.properties). */
    protected void openPractice(String path) {
        driver().get(ConfigReader.get("practice.base.url") + path);
    }
}
