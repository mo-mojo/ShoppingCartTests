package com.topshop.tests;

import com.topshop.base.BasePage;
import com.topshop.base.BaseTest;
import com.topshop.configs.Config;
import com.topshop.utils.DriverFactory;
import io.qameta.allure.Epic;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.time.Duration;

@Epic("Shopping Cart")
@Test(groups = "UI")
public class UITests extends BaseTest {

    private static final int DEFAULT_WAIT_SECONDS = 10;
    protected WebDriver driver;
    protected BasePage basePage;

    @BeforeClass
    public void setup() {
        driver = DriverFactory.getDriverInstance();
        driver.manage().timeouts().scriptTimeout(Duration.ofSeconds(DEFAULT_WAIT_SECONDS));
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));
        basePage = new BasePage(driver, new WebDriverWait(driver, Duration.ofSeconds(DEFAULT_WAIT_SECONDS)));
    }

    @Test(description = "Adding valid items updates subtotal and discount correctly")
    @Severity(SeverityLevel.BLOCKER)
    public void addValidItems() {
        driver.get(Config.getBaseUrl());
        basePage.addItem("Shirt", 10d, 3);
        basePage.addItem("Socks", 10d, 7);
        Assert.assertEquals(basePage.getSubtotal(), 100d, "Subtotal should be 100.00");
        Assert.assertEquals(basePage.getDiscount(), 0d, "Discount should be 0 %");
        Assert.assertEquals(basePage.getTotal(), 100d, "Total should be 100.00");
    }

    @Test(description = "Applying valid discount code updates subtotal and discount correctly")
    @Severity(SeverityLevel.CRITICAL)
    public void applyDiscount() {
        driver.get(Config.getBaseUrl());
        basePage.addItem("Jeans", 100d, 1);
        basePage.applyDiscount("HALF");
        Assert.assertEquals(basePage.getSubtotal(), 100d, "Subtotal should be 100.00");
        Assert.assertEquals(basePage.getDiscount(), -50d, "Discount should be 50 %");
        Assert.assertEquals(basePage.getTotal(), 50d, "Total should be 50.00");
    }

    @Test(description = "Applying valid discount code with multiple items updates subtotal and discount correctly")
    @Severity(SeverityLevel.CRITICAL)
    public void applyDiscountMultiple() {
        driver.get(Config.getBaseUrl());
        basePage.addItem("Shirt", 10d, 3);
        basePage.addItem("Socks", 10d, 2);
        basePage.addItem("Jeans", 50d, 1);
        basePage.applyDiscount("SAVE10");
        Assert.assertEquals(basePage.getSubtotal(), 100d, "Subtotal should be 100.00");
        Assert.assertEquals(basePage.getDiscount(), -10d, "Discount should be 10 %");
        Assert.assertEquals(basePage.getTotal(), 90d, "Total should be 90.00");
    }

    @AfterClass
    public void tearDown() {
        DriverFactory.closeBrowser();
    }
}
