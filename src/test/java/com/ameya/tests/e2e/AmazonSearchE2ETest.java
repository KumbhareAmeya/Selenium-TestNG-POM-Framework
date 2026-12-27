package com.ameya.tests.e2e;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

import com.ameya.framework.listeners.RetryAnalyzer;
import com.ameya.framework.pages.HomePage;
import com.ameya.framework.pages.ProductDetailsPage;
import com.ameya.framework.pages.SearchResultsPage;
import com.ameya.framework.utils.ExtentManager;
import com.ameya.tests.base.BaseTest;
import com.ameya.tests.dataproviders.TestDataProvider;
import java.util.List;
import java.util.Map;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

/**
 * END-TO-END tests on Amazon (Page Object Model + data from Excel).
 * Flow: open home -> search product -> validate results -> open product -> validate details.
 */
public class AmazonSearchE2ETest extends BaseTest {

    @Test(description = "Smoke: Amazon home page loads and the search box is available", priority = 1)
    public void homePageLoads() {
        HomePage home = new HomePage(driver()).open();

        assertTrue(home.getPageTitle().toLowerCase().contains("amazon"),
                "Page title should contain 'Amazon' but was: " + home.getPageTitle());
        assertTrue(home.isSearchBoxDisplayed(), "Search box should be visible");
    }

    @Test(description = "Mouse hover on 'Account & Lists' shows the Sign in flyout", priority = 2)
    public void hoverOnAccountMenuShowsSignIn() {
        HomePage home = new HomePage(driver()).open();

        home.hoverOverAccountMenu();                      // Actions.moveToElement

        assertTrue(home.isSignInFlyoutDisplayed(), "Sign in flyout should appear after hovering");
    }

    @Test(description = "Search a product (data from Excel) and validate the product details",
          dataProvider = "amazonSearchData", dataProviderClass = TestDataProvider.class,
          retryAnalyzer = RetryAnalyzer.class, priority = 3)
    public void searchProductAndValidateDetails(Map<String, String> data) {
        String keyword = data.get("SearchKeyword");
        String expected = data.get("ExpectedTitleContains");
        int minResults = Integer.parseInt(data.get("MinResults"));

        // Step 1: open Amazon
        HomePage home = new HomePage(driver()).open();

        // Step 2: search for the product
        SearchResultsPage results = home.searchFor(keyword);

        // Step 3: validate the search results page
        int count = results.getResultCount();
        ExtentManager.log("Results found on first page: " + count);
        assertTrue(count >= minResults, "Expected at least " + minResults + " results but found " + count);

        List<String> titles = results.getResultTitles();
        boolean anyMatch = titles.stream().anyMatch(t -> t.toLowerCase().contains(expected.toLowerCase()));
        assertTrue(anyMatch, "At least one result title should contain '" + expected + "'");

        // Step 4: open the first result that matches the expected text
        ProductDetailsPage product = results.openFirstResultContaining(expected);

        // Step 5: validate the product details page
        String productTitle = product.getProductTitle();
        ExtentManager.log("Product title: " + productTitle);
        assertFalse(productTitle.isBlank(), "Product title should not be empty");
        assertTrue(productTitle.toLowerCase().contains(expected.toLowerCase()),
                "Product title should contain '" + expected + "' but was: " + productTitle);

        // SoftAssert: collect all remaining checks, report every failure together at the end
        SoftAssert soft = new SoftAssert();
        String price = product.getPrice();
        ExtentManager.log("Price: " + price + " | Rating: " + product.getRating()
                + " | Availability: " + product.getAvailability());
        soft.assertTrue(price.matches(".*\\d.*"), "Price should contain digits but was: '" + price + "'");
        soft.assertTrue(product.isAddToCartOrBuyNowDisplayed(), "Add to Cart or Buy Now should be displayed");
        soft.assertAll();
    }
}
