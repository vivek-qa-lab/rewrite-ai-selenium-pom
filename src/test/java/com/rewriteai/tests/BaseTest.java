package com.rewriteai.tests;

import com.rewriteai.config.ConfigReader;
import com.rewriteai.config.DriverFactory;
import com.rewriteai.pages.PasscodeGatePage;
import com.rewriteai.pages.RewritePage;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

/**
 * Shared browser setup for the UI tests.
 *
 * <p>Every test method gets a brand new browser and a fresh page load, so one test
 * can never leave state behind for the next one. The app keeps the passcode in the
 * browser session, which is exactly why a clean session matters here.</p>
 */
public abstract class BaseTest {

    protected WebDriver driver;
    protected PasscodeGatePage gatePage;

    @BeforeMethod(alwaysRun = true)
    public void openApp() {
        driver = DriverFactory.create();
        gatePage = new PasscodeGatePage(driver).open(ConfigReader.baseUrl());
    }

    @AfterMethod(alwaysRun = true)
    public void closeApp() {
        DriverFactory.quit();
    }

    /** Unlocks the demo and returns the rewrite screen. */
    protected RewritePage openRewritePage() {
        return gatePage.unlockWithCorrectPasscode(ConfigReader.passcode());
    }
}
