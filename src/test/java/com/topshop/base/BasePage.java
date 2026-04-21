package com.topshop.base;

import com.topshop.inputs.DiscountCode;
import io.qameta.allure.Step;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class BasePage {

    private static final int DEFAULT_WAIT_SECONDS = 10;

    protected final WebDriver driver;
    private final WebDriverWait wait;

    public BasePage(WebDriver driver, WebDriverWait wait) {
        this.driver = driver;
        this.wait = wait;
        PageFactory.initElements(driver, this);
    }

    @FindBy(id = "itemName")
    private WebElement itemNameInput;

    @FindBy(id = "itemPrice")
    private WebElement itemPriceInput;

    @FindBy(id = "itemQuantity")
    private WebElement itemQuantityInput;

    @FindBy(id = "discountCode")
    private WebElement discountCodeInput;

    @FindBy(id = "applyDiscount")
    private WebElement applyDiscountButton;

    @FindBy(css = "[type='submit']")
    private WebElement addToCartButton;

    @FindBy(id = "subtotal")
    private WebElement subtotalAmountField;

    @FindBy(id = "discount")
    private WebElement discountField;

    @FindBy(id = "total")
    private WebElement totalAmountField;

    @Step("Add item to a cart")
    public void addItem(String itemName, double price, int quantity) {
        String subtotalBefore = subtotalAmountField.getText();
        itemNameInput.clear();
        itemNameInput.sendKeys(itemName);
        itemPriceInput.clear();
        itemPriceInput.sendKeys(String.valueOf(price));
        itemQuantityInput.clear();
        itemQuantityInput.sendKeys(String.valueOf(quantity));
        addToCartButton.click();
        wait.until(ExpectedConditions.not(
                ExpectedConditions.textToBePresentInElement(subtotalAmountField, subtotalBefore)
        ));
    }

    @Step("Apply discount to a cart")
    public void applyDiscount(String discountCode) {
        String totalBefore = totalAmountField.getText();
        discountCodeInput.clear();
        discountCodeInput.sendKeys(discountCode);
        applyDiscountButton.click();
        wait.until(ExpectedConditions.alertIsPresent());
        driver.switchTo().alert().accept();
        wait.until(ExpectedConditions.not(
                ExpectedConditions.textToBePresentInElement(totalAmountField, totalBefore)
        ));
    }

    @Step("Get subtotal amount")
    public double getSubtotal() {
        return parseAmount(subtotalAmountField.getText());
    }

    @Step("Get discount amount")
    public double getDiscount() {
        return parseAmount(discountField.getText());
    }

    @Step("Get total amount")
    public double getTotal() {
        return parseAmount(totalAmountField.getText());
    }

    private double parseAmount(String value) {
        return Double.parseDouble(value.replace("$", "").trim());
    }
}
