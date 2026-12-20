package com.rewriteai.pages;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

import com.rewriteai.config.ConfigReader;
import com.rewriteai.report.StepLog;
import com.rewriteai.support.RetryHelper;

import org.openqa.selenium.TimeoutException;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * Screen 2: the rewrite screen.
 *
 * <p>Holds the text box, the character counter, the six style chips, the Rewrite
 * button and the inline error line. When a rewrite succeeds the app reveals the
 * result panel, so the action that starts a rewrite hands back a
 * {@link ResultPanel}.</p>
 */
public class RewritePage extends BasePage {

    private static final By APP_ROOT = By.id("app");
    private static final By TEXT_AREA = By.id("src");
    private static final By CHARACTER_COUNTER = By.id("count");
    private static final By STYLE_CHIPS = By.cssSelector("#styles .chip");
    private static final By REWRITE_BUTTON = By.id("go");
    private static final By ERROR_MESSAGE = By.id("err");
    private static final By BUSY_SPINNER = By.cssSelector("#go .spinner");

    public RewritePage(WebDriver driver) {
        super(driver);
    }

    /** Waits until the rewrite screen is the visible screen. */
    public RewritePage waitUntilLoaded() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(APP_ROOT));
        wait.until(ExpectedConditions.visibilityOfElementLocated(TEXT_AREA));
        return this;
    }

    public boolean isShown() {
        return isShown(APP_ROOT);
    }

    public RewritePage typeText(String text) {
        type(TEXT_AREA, text);
        return this;
    }

    /** The text the textarea actually holds, after the browser applied maxlength. */
    public String enteredText() {
        return visible(TEXT_AREA).getAttribute("value");
    }

    public String characterCounter() {
        return textOf(CHARACTER_COUNTER);
    }

    /** The six style names in the order they appear. */
    public List<String> styleLabels() {
        List<String> labels = new ArrayList<>();
        for (WebElement chip : driver.findElements(STYLE_CHIPS)) {
            labels.add(chip.getText().trim());
        }
        return labels;
    }

    /** Clicks a style chip by its visible name, for example "Shorten". */
    public RewritePage selectStyle(String styleName) {
        for (WebElement chip : driver.findElements(STYLE_CHIPS)) {
            if (chip.getText().trim().equalsIgnoreCase(styleName)) {
                chip.click();
                wait.until(ExpectedConditions.attributeToBe(chip, "aria-pressed", "true"));
                return this;
            }
        }
        throw new NoSuchElementException("No style chip called \"" + styleName + "\" on the page");
    }

    /** The style that is currently pressed, or an empty string if none is. */
    public String selectedStyle() {
        for (WebElement chip : driver.findElements(STYLE_CHIPS)) {
            if ("true".equals(chip.getAttribute("aria-pressed"))) {
                return chip.getText().trim();
            }
        }
        return "";
    }

    /** Clicks Rewrite and returns immediately. Used when we expect the app to complain. */
    public RewritePage clickRewrite() {
        click(REWRITE_BUTTON);
        return this;
    }

    /**
     * Clicks Rewrite and waits for this rewrite to finish.
     *
     * <p>Waiting for the result panel alone is not enough once a panel is already on
     * screen from an earlier rewrite: it never disappears, so a stale result could be
     * read. The app shows a spinner inside the button while the request is running, so
     * we wait for the spinner to appear and then to go away, and only then read.</p>
     */
    public ResultPanel clickRewriteExpectingResult() {
        int maxRetries = ConfigReader.retryAttempts();
        long backoff = ConfigReader.retryBackoffMillis();

        click(REWRITE_BUTTON);
        waitForRewriteToFinish();

        for (int retry = 1; retry <= maxRetries && isBusyError(); retry++) {
            StepLog.info("Retry " + retry + " of " + maxRetries
                    + " for the rewrite: the app reported the free AI was busy");
            RetryHelper.pause(backoff);
            backoff = backoff * 2;
            click(REWRITE_BUTTON);
            waitForRewriteToFinish();
        }
        if (isBusyError()) {
            StepLog.info("Retries exhausted: the app still reports the AI as busy");
        }
        return new ResultPanel(driver).waitUntilShown();
    }

    /** True when the inline error is the app's "the free AI is busy" message. */
    private boolean isBusyError() {
        return isShownNow(ERROR_MESSAGE) && textOf(ERROR_MESSAGE).toLowerCase().contains("busy");
    }

    private void waitForRewriteToFinish() {
        try {
            shortWait.until(ExpectedConditions.presenceOfElementLocated(BUSY_SPINNER));
        } catch (TimeoutException ignored) {
            // A very fast answer can finish before the first check; carry on.
        }
        wait.until(ExpectedConditions.invisibilityOfElementLocated(BUSY_SPINNER));
        wait.until(ExpectedConditions.elementToBeClickable(REWRITE_BUTTON));
    }

    public boolean isErrorShown() {
        return isShown(ERROR_MESSAGE);
    }

    public String errorMessage() {
        return textOf(ERROR_MESSAGE);
    }
}
