package com.rewriteai.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Screen 1: the passcode gate.
 *
 * <p>The app opens on a "Private demo" card with a passcode box. Typing the right
 * passcode and pressing Unlock swaps the gate for the rewrite screen. A wrong
 * passcode shows a red message and leaves you on the gate.</p>
 */
public class PasscodeGatePage extends BasePage {

    private static final By GATE_SECTION = By.id("gate");
    private static final By PASSCODE_INPUT = By.id("pc");
    private static final By UNLOCK_BUTTON = By.id("unlock");
    private static final By ERROR_MESSAGE = By.id("gateErr");

    public PasscodeGatePage(WebDriver driver) {
        super(driver);
    }

    /** Opens the app and waits for the gate to be on screen. */
    public PasscodeGatePage open(String url) {
        driver.get(url);
        visible(PASSCODE_INPUT);
        return this;
    }

    public PasscodeGatePage enterPasscode(String passcode) {
        type(PASSCODE_INPUT, passcode);
        return this;
    }

    public PasscodeGatePage clickUnlock() {
        click(UNLOCK_BUTTON);
        return this;
    }

    /** Types the correct passcode, presses Unlock and returns the rewrite screen. */
    public RewritePage unlockWithCorrectPasscode(String passcode) {
        enterPasscode(passcode);
        clickUnlock();
        return new RewritePage(driver).waitUntilLoaded();
    }

    /**
     * Types a passcode we expect to be rejected and waits for the error message.
     * Returns this page, because the app should still be sitting on the gate.
     */
    public PasscodeGatePage unlockWithWrongPasscode(String passcode) {
        enterPasscode(passcode);
        clickUnlock();
        visible(ERROR_MESSAGE);
        return this;
    }

    public boolean isGateShown() {
        return isShown(GATE_SECTION);
    }

    public boolean isErrorShown() {
        return isShown(ERROR_MESSAGE);
    }

    public String errorMessage() {
        return textOf(ERROR_MESSAGE);
    }
}
