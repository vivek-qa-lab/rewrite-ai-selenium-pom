package com.rewriteai.tests;

import com.rewriteai.pages.PasscodeGatePage;
import com.rewriteai.pages.RewritePage;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * The first screen: the passcode gate.
 */
public class PasscodeGateTest extends BaseTest {

    @Test(description = "A wrong passcode is rejected and the app stays locked")
    public void wrongPasscodeIsRejected() {
        PasscodeGatePage page = gatePage.unlockWithWrongPasscode("definitely-not-the-passcode");

        Assert.assertTrue(page.isErrorShown(), "The red error line should be shown");
        Assert.assertEquals(page.errorMessage(), "That passcode is not right.",
                "The error should say the passcode is not right");
        Assert.assertTrue(page.isGateShown(), "The gate should still be on screen");
    }

    @Test(description = "The correct passcode unlocks the rewrite screen")
    public void correctPasscodeOpensTheApp() {
        RewritePage page = openRewritePage();

        Assert.assertTrue(page.isShown(), "The rewrite screen should be visible");
        Assert.assertFalse(gatePage.isGateShown(), "The gate should be gone once unlocked");
        Assert.assertEquals(page.styleLabels().size(), 6, "All six styles should be listed");
    }

    @Test(description = "Pressing Unlock with an empty box does nothing at all")
    public void emptyPasscodeDoesNotUnlock() {
        gatePage.clickUnlock();

        Assert.assertTrue(gatePage.isGateShown(), "The gate should still be on screen");
        Assert.assertFalse(gatePage.isErrorShown(),
                "An empty box should not raise an error, the app just ignores it");
    }
}
