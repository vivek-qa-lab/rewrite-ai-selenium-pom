package com.rewriteai.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Reads the test configuration.
 *
 * <p>Values come from src/test/resources/config.properties, but any value can be
 * overridden by a JVM system property (-Dpasscode=...) or an environment variable
 * (PASSCODE). That order matters: system property first, then environment, then
 * the file. CI uses the environment variable, so the passcode never has to live in
 * the repository if you would rather keep it out.</p>
 */
public final class ConfigReader {

    private static final Properties FILE_VALUES = loadFile();

    private ConfigReader() {
    }

    public static String baseUrl() {
        return value("base.url", "https://rewrite-ai-web.pages.dev");
    }

    /**
     * The demo passcode. It is never stored in this repository: it comes from the
     * environment ({@code PASSCODE}) or a system property ({@code -Dpasscode=...}),
     * and CI reads it from the REWRITE_PASSCODE repository secret. Asking for it
     * without one set stops the run with a clear message rather than sending an
     * empty passcode to the app.
     */
    public static String passcode() {
        String passcode = value("passcode", "");
        if (passcode.isBlank()) {
            throw new IllegalStateException("No passcode configured. Set the PASSCODE environment "
                    + "variable, or pass -Dpasscode=... on the command line. The passcode is not "
                    + "stored in this repository on purpose.");
        }
        return passcode;
    }

    public static String browser() {
        return value("browser", "chrome");
    }

    public static boolean headless() {
        return Boolean.parseBoolean(value("headless", "true"));
    }

    public static int timeoutSeconds() {
        return Integer.parseInt(value("timeout.seconds", "20"));
    }

    /** How many times a busy answer is retried before the test fails. */
    public static int retryAttempts() {
        return Integer.parseInt(value("retry.attempts", "3"));
    }

    /** First backoff in milliseconds; it doubles on every retry. */
    public static long retryBackoffMillis() {
        return Long.parseLong(value("retry.backoff.ms", "2000"));
    }

    public static int shortTimeoutSeconds() {
        return Integer.parseInt(value("short.timeout.seconds", "5"));
    }

    private static Properties loadFile() {
        Properties properties = new Properties();
        try (InputStream stream = ConfigReader.class.getClassLoader()
                .getResourceAsStream("config.properties")) {
            if (stream != null) {
                properties.load(stream);
            }
        } catch (IOException e) {
            throw new IllegalStateException("config.properties could not be read", e);
        }
        return properties;
    }

    /** System property wins, then environment variable, then the file, then the fallback. */
    private static String value(String key, String fallback) {
        String systemValue = System.getProperty(key);
        if (isSet(systemValue)) {
            return systemValue.trim();
        }
        String environmentValue = System.getenv(key.toUpperCase().replace('.', '_'));
        if (isSet(environmentValue)) {
            return environmentValue.trim();
        }
        String fileValue = FILE_VALUES.getProperty(key);
        if (isSet(fileValue)) {
            return fileValue.trim();
        }
        return fallback;
    }

    private static boolean isSet(String value) {
        return value != null && !value.isBlank();
    }
}
