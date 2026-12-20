package com.rewriteai.report;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import com.rewriteai.config.ConfigReader;

/**
 * Creates the one Extent report for the whole run.
 *
 * <p>The report is written to target/extent-report/index.html. Open that file in a
 * browser to see every test, its steps and a screenshot of any failure.</p>
 */
public final class ExtentManager {

    private static ExtentReports extent;

    private ExtentManager() {
    }

    public static synchronized ExtentReports getInstance() {
        if (extent == null) {
            ExtentSparkReporter spark = new ExtentSparkReporter("target/extent-report/index.html");
            spark.config().setTheme(Theme.DARK);
            spark.config().setDocumentTitle("Rewrite AI Web - Test Report");
            spark.config().setReportName("Rewrite AI Web - Selenium run");

            extent = new ExtentReports();
            extent.attachReporter(spark);
            extent.setSystemInfo("Application", ConfigReader.baseUrl());
            extent.setSystemInfo("Browser", ConfigReader.browser());
            extent.setSystemInfo("Headless", String.valueOf(ConfigReader.headless()));
            extent.setSystemInfo("Java", System.getProperty("java.version"));
            extent.setSystemInfo("OS", System.getProperty("os.name"));
        }
        return extent;
    }

    public static synchronized void flush() {
        if (extent != null) {
            extent.flush();
        }
    }
}
