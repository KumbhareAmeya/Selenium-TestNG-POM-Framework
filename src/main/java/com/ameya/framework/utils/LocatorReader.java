package com.ameya.framework.utils;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import org.openqa.selenium.By;

/**
 * Turns entries of locators/amazon-locators.properties into Selenium By objects.
 *   home.searchBox=id=twotabsearchtextbox        -> By.id("twotabsearchtextbox")
 *   product.price=css=span.a-offscreen || id=x    -> two fallback locators
 */
public final class LocatorReader {

    private static final Properties PROPS = new Properties();

    static {
        try (InputStream in = LocatorReader.class.getClassLoader()
                .getResourceAsStream("locators/amazon-locators.properties")) {
            if (in == null) {
                throw new IllegalStateException("locators/amazon-locators.properties not found on the classpath");
            }
            PROPS.load(in);
        } catch (IOException e) {
            throw new IllegalStateException("Unable to load locators file", e);
        }
    }

    private LocatorReader() { }

    /** First (primary) locator for a key. */
    public static By by(String key) {
        return list(key).get(0);
    }

    /** All locators (primary + fallbacks) for a key, in order. */
    public static List<By> list(String key) {
        String raw = PROPS.getProperty(key);
        if (raw == null) {
            throw new IllegalArgumentException("Locator key not found: " + key);
        }
        List<By> locators = new ArrayList<>();
        for (String spec : raw.split("\\|\\|")) {
            locators.add(parse(spec.trim()));
        }
        return locators;
    }

    private static By parse(String spec) {
        int idx = spec.indexOf('=');
        if (idx < 0) {
            throw new IllegalArgumentException("Locator must look like strategy=value, got: " + spec);
        }
        String strategy = spec.substring(0, idx).trim().toLowerCase();
        String value = spec.substring(idx + 1).trim();
        switch (strategy) {
            case "id":              return By.id(value);
            case "name":            return By.name(value);
            case "css":             return By.cssSelector(value);
            case "xpath":           return By.xpath(value);
            case "linktext":        return By.linkText(value);
            case "partiallinktext": return By.partialLinkText(value);
            case "classname":       return By.className(value);
            case "tagname":         return By.tagName(value);
            default: throw new IllegalArgumentException("Unknown locator strategy: " + strategy);
        }
    }
}
