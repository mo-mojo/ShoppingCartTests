package com.topshop;

import com.topshop.configs.Environments;
import com.topshop.utils.DriverFactory;
import io.qameta.allure.Allure;
import io.qameta.allure.Attachment;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

@Slf4j
public class TestListener implements ITestListener {

    private final ThreadLocal<AllureRestAssured> allureFilter = new ThreadLocal<>();

    @Override
    public void onTestStart(ITestResult result) {
        log.info(String.join(StringUtils.SPACE, "[Test", result.getMethod().getMethodName(), "STARTED]"));
        if (Environments.enableApiLogs) {
            allureFilter.set(new AllureRestAssured());
            RestAssured.filters(allureFilter.get());
        }
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        log.info(String.join(StringUtils.SPACE, "[Test", result.getMethod().getMethodName(), "PASSED]"));
        Allure.description("Test PASSED");
        clearMemory();
    }

    @Override
    public void onTestFailure(ITestResult result) {
        log.info(String.join(StringUtils.SPACE, "[Test", result.getMethod().getMethodName(), "FAILED]"));
        Allure.description("Test FAILED");
        if (isUiTest(result)) {
            log.debug("This is a UI test: {}", result.getMethod().getMethodName());
            addAttachments();
        } else {
            log.debug("This is an API test: {}", result.getMethod().getMethodName());
        }
        clearMemory();
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        log.info(String.join(StringUtils.SPACE, "[Test", result.getMethod().getMethodName(), "SKIPPED]"));
        clearMemory();
    }

    @Override
    public void onStart(ITestContext context) {
        log.info(String.join(StringUtils.SPACE, "[All", context.getCurrentXmlTest().getName(), "tests STARTED]"));
    }

    @Override
    public void onFinish(ITestContext context) {
        log.info(String.join(StringUtils.SPACE, "[All", context.getCurrentXmlTest().getName(), "tests FINISHED]"));
    }

    private void clearMemory() {
        if (allureFilter.get() != null) {
            allureFilter.remove();
            RestAssured.reset();
        }
    }

    private void addAttachments() {
        WebDriver driver = DriverFactory.getDriverInstance();
        addScreenshot(driver);
        addURL(driver);
        addPageDom(driver);
    }

    @Attachment(value = "Screenshot", type = "image/png")
    private byte[] addScreenshot(WebDriver driver) {
        return ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
    }

    @Attachment(value = "Current URL", type = "text/plain")
    private String addURL(WebDriver driver) {
        return driver.getCurrentUrl();
    }

    @Attachment(value = "Page Source", type = "text/plain")
    private String addPageDom(WebDriver driver) {
        return driver.getPageSource();
    }

    private boolean isUiTest(ITestResult result) {
        for (String group : result.getMethod().getGroups()) {
            if (group.equalsIgnoreCase("UI")) return true;
        }
        return false;
    }
}