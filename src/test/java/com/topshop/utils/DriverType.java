package com.topshop.utils;

import io.github.bonigarcia.wdm.WebDriverManager;
import lombok.extern.slf4j.Slf4j;
import org.openqa.selenium.MutableCapabilities;
import org.openqa.selenium.UnexpectedAlertBehaviour;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.logging.LogType;
import org.openqa.selenium.logging.LoggingPreferences;
import org.openqa.selenium.remote.CapabilityType;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;
import java.util.logging.Level;

import static java.util.UUID.randomUUID;

@Slf4j
public enum DriverType {

    CHROME {
        private final List<String> knownNames = Arrays.asList("chrome", "googlechrome", "google_chrome");

        @Override
        public MutableCapabilities getDesiredCapabilities() {
            LoggingPreferences preferences = new LoggingPreferences();
            preferences.enable(LogType.BROWSER, Level.ALL);
            preferences.enable(LogType.PERFORMANCE, Level.ALL);

            ChromeOptions options = new ChromeOptions();
            options.setCapability(CapabilityType.ACCEPT_INSECURE_CERTS, true);
            options.setCapability(CapabilityType.UNHANDLED_PROMPT_BEHAVIOUR, UnexpectedAlertBehaviour.IGNORE);

            if (System.getProperty("os.name").contains("Mac")) {
                options.setBinary("/Applications/Google Chrome.app/Contents/MacOS/Google Chrome");
            }

            options.addArguments("--disable-popup-blocking");
            options.addArguments("--disable-notifications");
            options.addArguments("--disable-extensions");
            options.addArguments("--disable-infobars");
            //Screen options
            options.addArguments("--window-size=1920,1080");
            options.addArguments("--enable-logging");
            options.addArguments("--v=1");
            options.addArguments("--user-data-dir=" + getChromeProfilePath());
            return options;
        }

        public WebDriver getWebDriverObject(MutableCapabilities capabilities) {
            WebDriverManager.chromedriver().browserVersionDetectionCommand("google-chrome --version")
                    .setup();
            return new ChromeDriver((ChromeOptions) capabilities);
        }

        @Override
        protected boolean isKnownAs(String name) {
            return knownNames.contains(name);
        }
    },

    HEADLESS_CHROME {
        private final List<String> knownNames = Arrays.asList("headlesschrome", "chromeheadless",
                "chrome_headless", "headless_chrome");

        @Override
        public MutableCapabilities getDesiredCapabilities() {
            ChromeOptions options = new ChromeOptions();
            options.setCapability(CapabilityType.ACCEPT_INSECURE_CERTS, true);
            options.setCapability(CapabilityType.UNHANDLED_PROMPT_BEHAVIOUR, UnexpectedAlertBehaviour.IGNORE);

            if (System.getProperty("os.name").contains("Mac")) {
                options.setBinary("/Applications/Google Chrome.app/Contents/MacOS/Google Chrome");
            }
            options.addArguments("--disable-popup-blocking");
            options.addArguments("--disable-notifications");
            options.addArguments("--disable-extensions");
            options.addArguments("--disable-infobars");

            options.addArguments("--headless=new");
            options.addArguments("--window-size=1920,1080");
            options.addArguments("--disable-gpu");

            options.addArguments("--disable-dev-shm-usage");
            options.addArguments("--disable-setuid-sandbox");
            options.addArguments("--ignore-certificate-errors");
            options.addArguments("--disable-blink-features=AutomationControlled");
            options.addArguments("--enable-logging");
            options.addArguments("--v=1");
            options.addArguments("--user-data-dir=" + getChromeProfilePath());
            return options;
        }

        public WebDriver getWebDriverObject(MutableCapabilities capabilities) {
            WebDriverManager.chromedriver().browserVersionDetectionCommand("google-chrome --version")
                    .setup();
            log.info("Browser version in setup: {}", WebDriverManager.chromedriver().getDriverVersions());
            return new ChromeDriver((ChromeOptions) capabilities);
        }

        @Override
        protected boolean isKnownAs(String name) {
            return knownNames.contains(name);
        }
    };

    public static DriverType from(String browser) {
        if (browser != null) {
            String trimmed = browser.trim().toLowerCase();
            for (DriverType candidate : DriverType.values()) {
                if (candidate.isKnownAs(trimmed))
                    return candidate;
            }
        }
        throw new IllegalArgumentException("\nUnsupported browser: " + browser + "\n");
    }

    private static String getChromeProfilePath() {
        String tempDir = "";
        try {
            Path dir = Paths.get("./target/profiles");
            Files.createDirectories(dir);
            tempDir = Files.createTempDirectory(dir.toAbsolutePath(), "chrome-profile-" + Thread.currentThread().getName()
                    + randomUUID()).toAbsolutePath().toString();
            log.info("chrome_profile_path:{}", tempDir);
        } catch (IOException e) {
            log.error("Failed to create directory (headless): {}", e.getMessage());
        }
        return tempDir;
    }

    protected abstract boolean isKnownAs(String name);

    public abstract MutableCapabilities getDesiredCapabilities();

    public abstract WebDriver getWebDriverObject(MutableCapabilities capabilities);

}

