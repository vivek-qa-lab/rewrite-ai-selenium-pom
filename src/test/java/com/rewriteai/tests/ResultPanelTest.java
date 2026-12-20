package com.rewriteai.tests;

import java.util.regex.Pattern;

import com.rewriteai.pages.ResultPanel;
import com.rewriteai.pages.RewritePage;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * The result panel: does it appear, does Copy confirm, is the timing shown.
 */
public class ResultPanelTest extends BaseTest {

    private static final String MESSY_TEXT = "i has went to the market yesterday and buyed three apple";
    private static final Pattern TIMING = Pattern.compile("^\\d+\\.\\d s$");

    @Test(description = "The result panel is hidden until a rewrite comes back, then shows the text")
    public void resultPanelAppearsAfterRewrite() {
        RewritePage page = openRewritePage();
        Assert.assertFalse(new ResultPanel(driver).isShown(), "No result panel before the first rewrite");

        page.typeText(MESSY_TEXT);
        ResultPanel panel = page.clickRewriteExpectingResult();

        Assert.assertTrue(panel.isShown(), "The result panel should be visible");
        Assert.assertFalse(panel.resultText().isBlank(), "The result should contain text");
    }

    @Test(description = "Copy confirms itself on the button")
    public void copyButtonConfirmsTheCopy() {
        RewritePage page = openRewritePage();
        page.typeText(MESSY_TEXT);
        ResultPanel panel = page.clickRewriteExpectingResult();

        panel.clickCopy();
        Assert.assertTrue(panel.copyConfirmationAppeared(),
                "The Copy button should read \"Copied\" after it is pressed");
        Assert.assertTrue(panel.copyConfirmationCleared(),
                "The Copy button should go back to \"Copy\" a moment later");
    }

    @Test(description = "The timing readout shows how long the rewrite took")
    public void timingReadoutIsShown() {
        RewritePage page = openRewritePage();
        page.typeText(MESSY_TEXT);
        ResultPanel panel = page.clickRewriteExpectingResult();

        String timing = panel.timingText();
        Assert.assertTrue(TIMING.matcher(timing).matches(),
                "The timing should look like \"1.4 s\", got: \"" + timing + "\"");

        double seconds = Double.parseDouble(timing.replace(" s", ""));
        Assert.assertTrue(seconds > 0, "The rewrite should have taken some time, got: " + seconds);
    }
}
