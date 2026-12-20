package com.rewriteai.api;

import static io.restassured.RestAssured.given;

import java.util.LinkedHashMap;
import java.util.Map;

import com.rewriteai.config.ConfigReader;
import com.rewriteai.support.RetryHelper;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

/**
 * Talks to the same endpoint the page calls.
 *
 * <p>The browser tests prove the screen behaves; these checks prove the contract
 * behind it: which passcode is accepted, which inputs are refused and with what
 * status code. Testing at this level catches things a UI test cannot, because the
 * text box has a maxlength that stops you typing more than 2000 characters.</p>
 */
public class RewriteApiClient {

    private static final String HEALTH_PATH = "/api/health";
    private static final String REWRITE_PATH = "/api/rewrite";
    private static final String PASSCODE_HEADER = "x-passcode";

    private final String baseUrl;
    private final String passcode;

    public RewriteApiClient() {
        this(ConfigReader.baseUrl(), ConfigReader.passcode());
    }

    public RewriteApiClient(String baseUrl, String passcode) {
        this.baseUrl = baseUrl;
        this.passcode = passcode;
    }

    /** Checks a passcode. 200 means accepted, 401 means rejected. */
    public Response health(String passcodeToCheck) {
        return request(passcodeToCheck).get(HEALTH_PATH);
    }

    /** Checks the passcode this client was built with. */
    public Response health() {
        return health(passcode);
    }

    /**
     * Sends text for rewriting in one of the six styles.
     *
     * <p>When the free AI tier answers 429 or {@code upstream_busy}, this waits and
     * sends the same request again, up to the configured number of retries. Every
     * retry is logged into the report.</p>
     */
    public Response rewrite(String text, String style) {
        return RetryHelper.until(
                () -> sendRewrite(text, style),
                response -> !isBusy(response),
                "a rewrite in the " + style + " style");
    }

    private Response sendRewrite(String text, String style) {
        Map<String, String> body = new LinkedHashMap<>();
        body.put("text", text);
        body.put("mode", style);
        return request(passcode)
                .contentType(ContentType.JSON)
                .body(body)
                .post(REWRITE_PATH);
    }

    /** True when the app is telling us the free AI is busy, not that the request was wrong. */
    private static boolean isBusy(Response response) {
        if (response.statusCode() == 429) {
            return true;
        }
        String error = errorOf(response);
        return "upstream_busy".equals(error) || "rate limited".equals(error);
    }

    private static String errorOf(Response response) {
        try {
            return response.jsonPath().getString("error");
        } catch (RuntimeException e) {
            return null;
        }
    }

    private RequestSpecification request(String passcodeToSend) {
        return given()
                .baseUri(baseUrl)
                .header(PASSCODE_HEADER, passcodeToSend)
                .accept(ContentType.JSON);
    }
}
