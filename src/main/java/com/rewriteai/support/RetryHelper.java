package com.rewriteai.support;

import java.util.function.Predicate;
import java.util.function.Supplier;

import com.rewriteai.config.ConfigReader;
import com.rewriteai.report.StepLog;

/**
 * Runs an action, and runs it again when the app says the free AI is busy.
 *
 * <p>The demo runs on the free Gemini tier, which answers HTTP 429 with
 * {@code upstream_busy} when calls arrive too fast. A test suite fires calls back to
 * back, so it has to wait and try again rather than fail on a queue that is simply
 * full. The retries are bounded and each one is written into the report, so a retry
 * is always visible and never hides a real failure: when the attempts run out the
 * caller still sees the failing result and asserts on it.</p>
 */
public final class RetryHelper {

    private RetryHelper() {
    }

    public static <T> T until(Supplier<T> action, Predicate<T> acceptable, String description) {
        int maxRetries = ConfigReader.retryAttempts();
        long backoff = ConfigReader.retryBackoffMillis();

        T result = action.get();
        for (int retry = 1; retry <= maxRetries && !acceptable.test(result); retry++) {
            StepLog.info("Retry " + retry + " of " + maxRetries + " for " + description
                    + ": the app reported the free AI was busy");
            pause(backoff);
            backoff = backoff * 2;
            result = action.get();
        }
        return result;
    }

    /** Waits out a rate limit. This is the one place a fixed pause is right. */
    public static void pause(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
