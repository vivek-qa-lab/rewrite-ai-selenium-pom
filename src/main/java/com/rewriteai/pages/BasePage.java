package com.rewriteai.pages;

import java.time.Duration;

import com.rewriteai.config.ConfigReader;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * The one place that knows how to talk to the browser.
 *
 * <p>Page classes inherit these helpers, so each page object only holds its own
 * locators and its own actions. There is no Thread.sleep anywhere: when the app
 * needs a moment, we wait for a specific condition (element visible, element
 * clickable, text equal to something) with a timeout, which is both faster and
 * steadier than a fixed pause.</p>
 */
public abstract class BasePage {

    protected final WebDriver driver;
    protected final WebDriverWait wait;
    protected final WebDriverWait shortWait;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(ConfigReader.timeoutSeconds()));
        this.shortWait = new WebDriverWait(driver, Duration.ofSeconds(ConfigReader.shortTimeoutSeconds()));
    }

    /** Waits until the element is present and visible, then returns it. */
    protected WebElement visible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    /** Waits until the element can be clicked, then clicks it. */
    protected void click(By locator) {
        wait.until(ExpectedConditions.elementToBeClickable(locator)).click();
    }

    /** Waits for the field, clears it, and types the text. */
    protected void type(By locator, String text) {
        WebElement element = visible(locator);
        element.clear();
        element.sendKeys(text);
    }

    /** Waits for the element to be visible and returns its visible text. */
    protected String textOf(By locator) {
        return visible(locator).getText();
    }

    /**
     * True when the element is visible right now. Uses the short timeout, because
     * "it should not be there" is an answer after a few seconds, not twenty.
     */
    protected boolean isShown(By locator) {
        try {
            shortWait.until(ExpectedConditions.visibilityOfElementLocated(locator));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    /** True when the element is visible at this instant, without waiting at all. */
    protected boolean isShownNow(By locator) {
        return driver.findElements(locator).stream().anyMatch(WebElement::isDisplayed);
    }

    /** True when the element disappears within the short timeout. */
    protected boolean isGone(By locator) {
        try {
            return shortWait.until(ExpectedConditions.invisibilityOfElementLocated(locator));
        } catch (TimeoutException e) {
            return false;
        }
    }

    /** Waits until the element's visible text equals the expected text. */
    protected boolean waitForText(By locator, String expectedText) {
        try {
            return shortWait.until(ExpectedConditions.textToBe(locator, expectedText));
        } catch (TimeoutException e) {
            return false;
        }
    }

    /** Waits until the element carries the given attribute value. */
    protected boolean waitForAttribute(By locator, String attribute, String expectedValue) {
        try {
            return shortWait.until(ExpectedConditions.attributeToBe(locator, attribute, expectedValue));
        } catch (TimeoutException e) {
            return false;
        }
    }

    public String currentUrl() {
        return driver.getCurrentUrl();
    }
}
