package com.ameya.framework.pages;

import com.ameya.framework.config.ConfigReader;
import com.ameya.framework.utils.ExtentManager;
import com.ameya.framework.utils.LocatorReader;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/** Amazon home page. Locators come from locators/amazon-locators.properties. */
public class HomePage extends BasePage {

    private final By searchBox = LocatorReader.by("home.searchBox");           // [By.id]
    private final By searchButton = LocatorReader.by("home.searchButton");     // [By.id]
    private final By accountMenu = LocatorReader.by("home.accountMenu");       // [By.id]
    private final By signInFlyout = LocatorReader.by("home.signInFlyout");     // [By.id]
    private final By continueShopping = LocatorReader.by("home.continueShopping"); // [By.cssSelector]

    public HomePage(WebDriver driver) {
        super(driver);
    }

    public HomePage open() {
        driver.get(ConfigReader.get("amazon.base.url"));
        dismissContinueShoppingIfShown();
        failIfCaptcha();
        ExtentManager.log("Opened Amazon home page: " + driver.getCurrentUrl());
        return this;
    }

    /** Amazon sometimes shows a 'Continue shopping' interstitial; click it if present. */
    private void dismissContinueShoppingIfShown() {
        if (isDisplayedNow(continueShopping)) {
            click(continueShopping);
        }
    }

    public boolean isSearchBoxDisplayed() {
        return isVisibleWithinWait(searchBox);
    }

    public SearchResultsPage searchFor(String keyword) {
        WebElement box = find(searchBox);
        box.clear();
        box.sendKeys(keyword);                 // WebElement interaction: type
        click(searchButton);                   // WebElement interaction: click
        failIfCaptcha();
        ExtentManager.log("Searched for: " + keyword);
        return new SearchResultsPage(driver);
    }

    /** Mouse hover (Actions.moveToElement) over the 'Account & Lists' menu. */
    public HomePage hoverOverAccountMenu() {
        hover(accountMenu);
        ExtentManager.log("Hovered over Account & Lists");
        return this;
    }

    public boolean isSignInFlyoutDisplayed() {
        return isVisibleWithinWait(signInFlyout);
    }
}
