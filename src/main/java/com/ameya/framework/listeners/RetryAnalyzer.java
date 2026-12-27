package com.ameya.framework.listeners;

import com.ameya.framework.config.ConfigReader;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

/** Re-runs a failed test up to retry.count times (useful for network / third-party site flakiness). */
public class RetryAnalyzer implements IRetryAnalyzer {

    private int attempts = 0;
    private final int maxRetries = ConfigReader.getInt("retry.count");

    @Override
    public boolean retry(ITestResult result) {
        if (attempts < maxRetries) {
            attempts++;
            return true;
        }
        return false;
    }
}
