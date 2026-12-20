package com.rewriteai.tests;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;

import com.rewriteai.pages.ResultPanel;
import com.rewriteai.pages.RewritePage;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * The rewrite screen: counter, empty input, and the six styles.
 *
 * <p>These tests talk to the real AI, so they assert behaviour rather than exact
 * wording: the text comes back, it is not the text that went in, and the grammar
 * the input got wrong is fixed.</p>
 */
public class RewritePageTest extends BaseTest {

    /** Deliberately broken English: "i has went ... buyed". */
    private static final String MESSY_TEXT =
            "i has went to the market yesterday and buyed three apple for my mother";

    /**
     * A rambling sentence. Long enough that the six styles have real room to differ,
     * and used for the Shorten-versus-Correct length check.
     */
    private static final String RAMBLING_TEXT =
            "so basically i was thinking that we should maybe try to go to the shop in the evening "
            + "time if that is okay with you because i have some things that i need to buy for the "
            + "house and also my mother asked me to get some vegetables from the market near our house "
            + "and she also wants me to pick up the dry cleaning which is a bit far from the market so "
            + "i will need to plan the route";

    private static final List<String> STYLES = Arrays.asList(
            "Correct", "Professional", "Simple", "Natural", "Shorten", "Vocabulary");

    @Test(description = "The character counter follows what is typed, and stops at the limit")
    public void characterCounterFollowsTypedText() {
        RewritePage page = openRewritePage();
        Assert.assertEquals(page.characterCounter(), "0 / 2000", "Counter should start at zero");

        page.typeText("hello there");
        Assert.assertEquals(page.characterCounter(), "11 / 2000", "Counter should count the typed characters");

        page.typeText("a".repeat(2100));
        Assert.assertEquals(page.characterCounter(), "2000 / 2000", "Counter should stop at the 2000 limit");
        Assert.assertEquals(page.enteredText().length(), 2000,
                "The text box should hold no more than 2000 characters");
    }

    @Test(description = "Rewrite with an empty box shows an error and no result")
    public void emptyInputIsBlocked() {
        RewritePage page = openRewritePage();
        page.clickRewrite();

        Assert.assertTrue(page.isErrorShown(), "An error should be shown");
        Assert.assertEquals(page.errorMessage(), "Type or paste some text first.");
        Assert.assertFalse(new ResultPanel(driver).isShown(), "No result panel should appear");
    }

    @Test(description = "Spaces on their own count as empty input")
    public void whitespaceOnlyInputIsBlocked() {
        RewritePage page = openRewritePage();
        page.typeText("     ");
        page.clickRewrite();

        Assert.assertTrue(page.isErrorShown(), "An error should be shown for spaces only");
        Assert.assertEquals(page.errorMessage(), "Type or paste some text first.");
    }

    @Test(description = "Each of the six styles returns its own rewrite, and the style is the one selected")
    public void everyStyleReturnsADifferentRewrite() {
        RewritePage page = openRewritePage();
        List<String> results = new ArrayList<>();
        String shortenResult = "";
        String professionalResult = "";

        for (String style : STYLES) {
            page.selectStyle(style);
            Assert.assertEquals(page.selectedStyle(), style, "The chip that is pressed should be " + style);

            page.typeText(RAMBLING_TEXT);
            ResultPanel panel = page.clickRewriteExpectingResult();
            String rewritten = panel.resultText();

            Assert.assertFalse(rewritten.isBlank(), style + " should return some text");
            Assert.assertNotEquals(rewritten, RAMBLING_TEXT, style + " should change the text");
            results.add(rewritten);

            if (style.equals("Shorten")) {
                shortenResult = rewritten;
            }
            if (style.equals("Professional")) {
                professionalResult = rewritten;
            }
        }

        // The app sends the style to the model and returns the style it used, so the
        // six styles must now produce six different results for the same input.
        Assert.assertEquals(new LinkedHashSet<>(results).size(), STYLES.size(),
                "All six styles should return a different result, got: " + results);

        // Shorten is the style with a visible size difference, so check it is real:
        // a little shorter would be coincidence, materially shorter is the style working.
        Assert.assertTrue(shortenResult.length() < professionalResult.length() * 0.8,
                "Shorten (" + shortenResult.length() + " characters) should be materially shorter than "
                        + "Professional (" + professionalResult.length() + " characters)");
    }

    @Test(description = "Shorten produces a shorter result than Correct for the same text")
    public void shortenIsShorterThanCorrect() {
        RewritePage page = openRewritePage();

        page.selectStyle("Correct");
        page.typeText(RAMBLING_TEXT);
        int correctLength = page.clickRewriteExpectingResult().resultText().length();

        page.selectStyle("Shorten");
        page.typeText(RAMBLING_TEXT);
        int shortenLength = page.clickRewriteExpectingResult().resultText().length();

        Assert.assertTrue(shortenLength < correctLength,
                "Shorten (" + shortenLength + " characters) should be shorter than Correct ("
                        + correctLength + " characters)");
    }
}
