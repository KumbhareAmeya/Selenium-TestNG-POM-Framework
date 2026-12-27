package com.ameya.framework.pages;

import com.ameya.framework.utils.ExtentManager;
import com.ameya.framework.utils.LocatorReader;
import java.util.List;
import java.util.stream.Collectors;
import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

/** Amazon search results page. */
public class SearchResultsPage extends BasePage {

    private final By resultContainer = LocatorReader.by("results.container"); // [By.cssSelector]
    private final By resultTitles = LocatorReader.by("results.titles");       // [By.cssSelector]

    public SearchResultsPage(WebDriver driver) {
        super(driver);
    }

    public int getResultCount() {
        wait.until(ExpectedConditions.numberOfElementsToBeMoreThan(resultContainer, 0)); // EXPLICIT wait
        return driver.findElements(resultContainer).size();                              // findElements -> List
    }

    public List<String> getResultTitles() {
        wait.until(ExpectedConditions.numberOfElementsToBeMoreThan(resultTitles, 0));
        return driver.findElements(resultTitles).stream()
                .map(WebElement::getText)
                .filter(text -> !text.isBlank())
                .collect(Collectors.toList());
    }

    /** Opens the first search result whose title contains the keyword (case-insensitive). */
    public ProductDetailsPage openFirstResultContaining(String keyword) {
        wait.until(ExpectedConditions.numberOfElementsToBeMoreThan(resultTitles, 0));
        for (WebElement title : driver.findElements(resultTitles)) {
            if (title.getText().toLowerCase().contains(keyword.toLowerCase())) {
                scrollIntoView(title);                        // JavaScriptExecutor
                try {
                    title.click();                            // normal click
                } catch (ElementClickInterceptedException e) {
                    js.executeScript("arguments[0].click();", title);  // fallback: JS click
                }
                ExtentManager.log("Opened result: " + title.getText());
                return new ProductDetailsPage(driver);
            }
        }
        throw new AssertionError("No search result title contained the keyword: " + keyword);
    }
}
