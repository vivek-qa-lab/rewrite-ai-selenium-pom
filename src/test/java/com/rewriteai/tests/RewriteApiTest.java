package com.rewriteai.tests;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;

import com.rewriteai.api.RewriteApiClient;
import com.rewriteai.config.ConfigReader;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

/**
 * The endpoint behind the page, checked without a browser.
 *
 * <p>The page can only send what fits in a 2000 character box and can only fail in
 * the ways the screen shows. These checks cover the contract directly: passcode
 * handling and the exact status codes for empty, oversized and unauthorised input.</p>
 */
public class RewriteApiTest {

    private static final List<String> STYLES = Arrays.asList(
            "correct", "professional", "simple", "natural", "shorten", "vocabulary");

    private RewriteApiClient api;

    @BeforeClass(alwaysRun = true)
    public void createClient() {
        api = new RewriteApiClient();
    }

    @Test(description = "Health check accepts the real passcode")
    public void healthAcceptsCorrectPasscode() {
        Response response = api.health();

        Assert.assertEquals(response.statusCode(), 200, "The health check should return 200");
        Assert.assertTrue(response.jsonPath().getBoolean("ok"), "The health check should report ok");
    }

    @Test(description = "Health check rejects a wrong passcode")
    public void healthRejectsWrongPasscode() {
        Response response = api.health("wrong-passcode");

        Assert.assertEquals(response.statusCode(), 401, "A wrong passcode should be refused");
        Assert.assertFalse(response.jsonPath().getBoolean("ok"), "The health check should report not ok");
    }

    @Test(description = "Rewrite rejects empty text with 400")
    public void rewriteRejectsEmptyText() {
        Response response = api.rewrite("", "correct");

        Assert.assertEquals(response.statusCode(), 400, "Empty text should be a 400");
        Assert.assertEquals(response.jsonPath().getString("error"), "empty");
    }

    @Test(description = "Rewrite rejects text over 2000 characters with 413")
    public void rewriteRejectsTooLongText() {
        Response response = api.rewrite("a".repeat(2001), "correct");

        Assert.assertEquals(response.statusCode(), 413, "Oversized text should be a 413");
        Assert.assertEquals(response.jsonPath().getString("error"), "too long");
    }

    @Test(description = "Rewrite rejects a wrong passcode with 401")
    public void rewriteRejectsWrongPasscode() {
        RewriteApiClient anonymous = new RewriteApiClient(ConfigReader.baseUrl(), "wrong-passcode");
        Response response = anonymous.rewrite("hello there", "correct");

        Assert.assertEquals(response.statusCode(), 401, "A wrong passcode should be a 401");
        Assert.assertEquals(response.jsonPath().getString("error"), "unauthorized");
    }

    @Test(description = "Every style is accepted, is reported back, and gives its own rewrite")
    public void everyStyleIsAcceptedAndReported() {
        String input = "so basically i was thinking that we should maybe try to go to the shop in the evening "
                + "time if that is okay with you because i have some things that i need to buy for the house "
                + "and also my mother asked me to get some vegetables from the market near our house";
        List<String> results = new ArrayList<>();
        String shortenResult = "";
        String professionalResult = "";

        for (String style : STYLES) {
            Response response = api.rewrite(input, style);

            Assert.assertEquals(response.statusCode(), 200, style + " should be accepted");
            String text = response.jsonPath().getString("text");
            Assert.assertNotNull(text, style + " should return text");
            Assert.assertFalse(text.isBlank(), style + " should return text that is not blank");
            Assert.assertEquals(response.jsonPath().getString("style"), style,
                    "The response should report the style that was requested");
            results.add(text);

            if (style.equals("shorten")) {
                shortenResult = text;
            }
            if (style.equals("professional")) {
                professionalResult = text;
            }
        }

        Assert.assertEquals(new LinkedHashSet<>(results).size(), STYLES.size(),
                "Each style should give a different rewrite, got: " + results);
        Assert.assertTrue(shortenResult.length() < professionalResult.length() * 0.8,
                "shorten (" + shortenResult.length() + ") should be materially shorter than professional ("
                        + professionalResult.length() + ")");
    }
}
