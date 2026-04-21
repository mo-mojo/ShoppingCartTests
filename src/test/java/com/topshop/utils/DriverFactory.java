package com.topshop.utils;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.openqa.selenium.MutableCapabilities;
import org.openqa.selenium.NoSuchSessionException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;

import static com.topshop.configs.EnvironmentManager.envConf;

/**
 * DriverFactory is a utility class for managing WebDriver instances.
 */
@Slf4j
public class DriverFactory {

    private static final ThreadLocal<WebDriver> driver = new ThreadLocal<>();

    private DriverFactory() {
        throw new IllegalStateException("Utility class");
    }

    /**
     * Gets the current WebDriver instance. If no instance exists or the session is invalid,
     * a new instance will be created automatically.
     *
     * @return WebDriver instance for the current thread
     * @throws IllegalStateException if driver initialization fails
     */
    public static WebDriver getDriverInstance() {
        try {
            WebDriver currentDriver = driver.get();
            if (currentDriver != null) {
                currentDriver.getCurrentUrl();
                return currentDriver;
            }
            log.debug("WebDriver instance not found. Creating a new one");
            return startNewDriverInstance();
        } catch (NoSuchSessionException e) {
            log.warn("WebDriver session has expired. New instance created");
            return startNewDriverInstance();
        } catch (WebDriverException e) {
            log.warn("WebDriver encountered an error. New instance created", e);
            return startNewDriverInstance();
        }
    }

    public static WebDriver startNewDriverInstance() {
        DriverType driverType = getDriverType();
        return startNewDriverInstance(driverType);
    }

    /**
     * Creates a new WebDriver instance of the specified type.
     * Any existing driver instance will be closed before creating the new one.
     *
     * @param driverType the type of WebDriver to create (Chrome, Firefox, Edge, etc.)
     * @return newly created WebDriver instance
     * @throws IllegalArgumentException if driverType is null
     * @throws IllegalStateException    if driver initialization fails
     */
    public static WebDriver startNewDriverInstance(DriverType driverType) {
        if (driverType == null) {
            throw new IllegalArgumentException("DriverType cannot be null");
        }
        closeBrowser();
        try {
            MutableCapabilities capabilities = driverType.getDesiredCapabilities();
            WebDriver newDriver = driverType.getWebDriverObject(capabilities);

            if (newDriver == null) {
                throw new IllegalStateException("Failed to initialize WebDriver of type: " + driverType);
            }
            driver.set(newDriver);
            log.info("WebDriver instance of type {} created successfully", driverType);
            return newDriver;
        } catch (Exception e) {
            log.error("Failed to create WebDriver instance of type {}", driverType, e);
            throw new IllegalStateException("WebDriver initialization failed", e);
        }
    }

    public static void closeBrowser() {
        try {
            WebDriver currentDriver = driver.get();
            if (currentDriver != null) {
                currentDriver.quit();
                log.debug("WebDriver instance closed successfully");
            }
        } catch (Exception e) {
            log.error("Error closing WebDriver instance", e);
        } finally {
            driver.remove();
        }
    }

    public static boolean isDriverExists() {
        return driver.get() != null;
    }

    /**
     * Determines the appropriate WebDriver type from environment configuration.
     * If the configuration is empty or invalid, defaults to Chrome.
     *
     * @return DriverType to use for creating WebDriver instances
     */
    public static DriverType getDriverType() {
        DriverType driverType = DriverType.CHROME;
        String browserType = envConf.getBrowser();

        if (!StringUtils.isEmpty(browserType)) {
            try {
                driverType = DriverType.from(browserType);
                log.debug("WebDriver type configured as: {}", driverType);
            } catch (IllegalArgumentException e) {
                log.warn("Invalid browser type '{}'. Default: Chrome", browserType, e);
            }
        } else {
            log.debug("No browser type configured. Default: Chrome");
        }
        return driverType;
    }
}
