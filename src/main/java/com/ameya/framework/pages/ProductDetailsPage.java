package com.ameya.framework.pages;

import com.ameya.framework.utils.LocatorReader;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Amazon product details page: title, price, rating, availability, buy buttons. */
public class ProductDetailsPage extends BasePage {

    private final By productTitle = LocatorReader.by("product.title");        // [By.id]
    private final List<By> price = LocatorReader.list("product.price");       // several CSS fallbacks
    private final List<By> rating = LocatorReader.list("product.rating");
    private final List<By> availability = LocatorReader.list("product.availability");
    private final List<By> addToCart = LocatorReader.list("product.addToCart");
    private final List<By> buyNow = LocatorReader.list("product.buyNow");

    public ProductDetailsPage(WebDriver driver) {
        super(driver);
        failIfCaptcha();
    }

    public String getProductTitle() {
        return getText(productTitle);          // waits for the title, then reads it
    }

    public String getPrice() {
        return firstNonBlankText(price);
    }

    public String getRating() {
        return firstNonBlankText(rating);
    }

    public String getAvailability() {
        return firstNonBlankText(availability);
    }

    public boolean isAddToCartOrBuyNowDisplayed() {
        return isAnyDisplayed(addToCart) || isAnyDisplayed(buyNow);
    }
}
