package com.rewriteai.report;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.rewriteai.config.DriverFactory;
import org.openqa.selenium.WebDriver;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

/**
 * Writes every test result into the Extent report.
 *
 * <p>On a failure it also takes a screenshot of the browser as it was at that
 * moment and attaches it to the test entry, so a failed run can be understood
 * without re-running it.</p>
 */
public class TestListener implements ITestListener {

    private static final ThreadLocal<ExtentTest> CURRENT_TEST = new ThreadLocal<>();

    /** The report entry of the test running on this thread, or null outside a test. */
    public static ExtentTest currentTest() {
        return CURRENT_TEST.get();
    }

    @Override
    public void onTestStart(ITestResult result) {
        CURRENT_TEST.set(ExtentManager.getInstance().createTest(result.getMethod().getMethodName()));
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        ExtentTest test = CURRENT_TEST.get();
        if (test != null) {
            test.log(Status.PASS, "Passed");
        }
    }

    @Override
    public void onTestFailure(ITestResult result) {
        ExtentTest test = CURRENT_TEST.get();
        if (test == null) {
            return;
        }
        test.log(Status.FAIL, result.getThrowable());
        WebDriver driver = DriverFactory.getDriver();
        if (driver == null) {
            return;
        }
        try {
            String path = ScreenshotUtils.capture(driver, result.getMethod().getMethodName());
            test.addScreenCaptureFromPath(path, "Screen at the moment of failure");
        } catch (Exception e) {
            test.log(Status.WARNING, "Screenshot could not be taken: " + e.getMessage());
        }
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        ExtentTest test = CURRENT_TEST.get();
        if (test != null) {
            test.log(Status.SKIP, "Skipped");
        }
    }

    @Override
    public void onFinish(ITestContext context) {
        ExtentManager.flush();
    }
}
