package com.rewriteai.report;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;

/**
 * Writes a step into the report of the test that is running right now.
 *
 * <p>Used for things worth seeing in the HTML report without failing the test, such
 * as a retry after the app said it was busy.</p>
 */
public final class StepLog {

    private StepLog() {
    }

    public static void info(String message) {
        System.out.println("[test-log] " + message);
        ExtentTest test = TestListener.currentTest();
        if (test != null) {
            test.log(Status.INFO, message);
        }
    }
}
