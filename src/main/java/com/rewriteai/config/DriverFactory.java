package com.rewriteai.config;

import java.time.Duration;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

/**
 * Creates and closes the browser.
 *
 * <p>Only this class knows how a browser is started. Tests and page objects ask for
 * a WebDriver and never care whether it is Chrome, Firefox or Edge, or whether it is
 * running headless. Selenium 4 downloads the matching driver by itself
 * (Selenium Manager), so there is no driver path to maintain.</p>
 *
 * <p>The driver is kept in a ThreadLocal so the report listener can take a screenshot
 * of the right browser when a test fails.</p>
 */
public final class DriverFactory {

    private static final ThreadLocal<WebDriver> CURRENT = new ThreadLocal<>();

    private DriverFactory() {
    }

    public static WebDriver create() {
        String browser = ConfigReader.browser().toLowerCase();
        WebDriver driver;
        switch (browser) {
            case "chrome":
                driver = new ChromeDriver(chromeOptions());
                break;
            case "firefox":
                driver = new FirefoxDriver(firefoxOptions());
                break;
            case "edge":
                driver = new EdgeDriver(edgeOptions());
                break;
            default:
                throw new IllegalArgumentException("Unsupported browser in config: " + browser);
        }

        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(ConfigReader.timeoutSeconds() * 2L));
        // No implicit wait on purpose: every wait in this framework is explicit,
        // so a missing element fails with a clear timeout instead of a slow guess.
        driver.manage().timeouts().implicitlyWait(Duration.ZERO);
        CURRENT.set(driver);
        return driver;
    }

    public static WebDriver getDriver() {
        return CURRENT.get();
    }

    public static void quit() {
        WebDriver driver = CURRENT.get();
        if (driver != null) {
            try {
                driver.quit();
            } finally {
                CURRENT.remove();
            }
        }
    }

    private static ChromeOptions chromeOptions() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--window-size=1440,900");
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--no-sandbox");
        if (ConfigReader.headless()) {
            options.addArguments("--headless=new");
        }
        return options;
    }

    private static FirefoxOptions firefoxOptions() {
        FirefoxOptions options = new FirefoxOptions();
        options.addArguments("--width=1440");
        options.addArguments("--height=900");
        if (ConfigReader.headless()) {
            options.addArguments("-headless");
        }
        return options;
    }

    private static EdgeOptions edgeOptions() {
        EdgeOptions options = new EdgeOptions();
        options.addArguments("--window-size=1440,900");
        if (ConfigReader.headless()) {
            options.addArguments("--headless=new");
        }
        return options;
    }
}
