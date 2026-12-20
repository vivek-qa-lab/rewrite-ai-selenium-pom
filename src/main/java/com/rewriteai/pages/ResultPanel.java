package com.rewriteai.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * Screen 3: the result panel.
 *
 * <p>Appears under the input once a rewrite comes back. It holds the rewritten
 * text, the Copy button, Rewrite again, and the time the request took.</p>
 */
public class ResultPanel extends BasePage {

    private static final By RESULT_CARD = By.id("resultCard");
    private static final By OUTPUT_TEXT = By.id("out");
    private static final By COPY_BUTTON = By.id("copy");
    private static final By TIMING_READOUT = By.id("ms");

    public ResultPanel(WebDriver driver) {
        super(driver);
    }

    public ResultPanel waitUntilShown() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(RESULT_CARD));
        wait.until(ExpectedConditions.visibilityOfElementLocated(OUTPUT_TEXT));
        return this;
    }

    public boolean isShown() {
        return isShown(RESULT_CARD);
    }

    public String resultText() {
        return textOf(OUTPUT_TEXT);
    }

    public ResultPanel clickCopy() {
        click(COPY_BUTTON);
        return this;
    }

    public String copyButtonLabel() {
        return textOf(COPY_BUTTON);
    }

    /** The button says "Copied" for under two seconds, then goes back to "Copy". */
    public boolean copyConfirmationAppeared() {
        return waitForText(COPY_BUTTON, "Copied");
    }

    public boolean copyConfirmationCleared() {
        return waitForText(COPY_BUTTON, "Copy");
    }

    /** The readout looks like "1.4 s". */
    public String timingText() {
        return textOf(TIMING_READOUT);
    }
}
