package com.ameya.framework.utils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;

/** Creates the Extent HTML report (target/extent-report/index.html) and tracks the current test per thread. */
public final class ExtentManager {

    private static ExtentReports extent;
    private static final ThreadLocal<ExtentTest> TEST = new ThreadLocal<>();

    private ExtentManager() { }

    private static synchronized ExtentReports instance() {
        if (extent == null) {
            ExtentSparkReporter spark = new ExtentSparkReporter("target/extent-report/index.html");
            spark.config().setReportName("Selenium TestNG POM Framework - Test Report");
            spark.config().setDocumentTitle("Automation Report");
            extent = new ExtentReports();
            extent.attachReporter(spark);
        }
        return extent;
    }

    public static void startTest(String name) {
        TEST.set(instance().createTest(name));
    }

    public static ExtentTest getTest() {
        return TEST.get();
    }

    /** Safe to call from anywhere; does nothing when no listener started a test. */
    public static void log(String message) {
        if (TEST.get() != null) {
            TEST.get().info(message);
        }
    }

    public static synchronized void flush() {
        if (extent != null) {
            extent.flush();
        }
    }
}
