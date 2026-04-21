package com.topshop.tests;

import com.topshop.base.BaseTest;
import com.topshop.inputs.DiscountCode;
import com.topshop.base.ErrorMessages;
import com.topshop.inputs.ItemDTO;
import com.topshop.models.CartModel;
import com.topshop.models.DiscountModel;
import com.topshop.models.ErrorModel;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.apache.http.HttpStatus;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

@Epic("Shopping Cart")
@Feature("Discount Functionality")
@Test(groups = "API")
public class DiscountTests extends BaseTest {

    private String cartId;
    private ErrorModel error;

    @BeforeMethod
    public void setCartId() {
        this.cartId = createCartAndGetId();
    }

    // ==================== Applying Discounts — Positive ====================

    @Test(description = "Apply SAVE10 returns success with 10% discount message")
    @Severity(SeverityLevel.CRITICAL)
    @Story("Apply Discount")
    public void applySave10() {
        DiscountModel response = apiClient.applyDiscount(cartId, DiscountCode.SAVE10.getCode());
        Assert.assertEquals(response.getMessage(), DISCOUNT_APPLIED);
        Assert.assertEquals(response.getDiscount(), DiscountCode.SAVE10.getLabel());
    }

    @Test(description = "Apply SAVE20 returns success with 20% discount message")
    @Severity(SeverityLevel.CRITICAL)
    @Story("Apply Discount")
    public void applySave20() {
        DiscountModel response = apiClient.applyDiscount(cartId, DiscountCode.SAVE20.getCode());
        Assert.assertEquals(response.getMessage(), DISCOUNT_APPLIED);
        Assert.assertEquals(response.getDiscount(), DiscountCode.SAVE20.getLabel());
    }

    @Test(description = "Apply HALF returns success with 50% discount message")
    @Severity(SeverityLevel.CRITICAL)
    @Story("Apply Discount")
    public void applyHalf() {
        DiscountModel response = apiClient.applyDiscount(cartId, DiscountCode.HALF.getCode());
        Assert.assertEquals(response.getMessage(), DISCOUNT_APPLIED);
        Assert.assertEquals(response.getDiscount(), DiscountCode.HALF.getLabel());
    }

    @Test(description = "Discount code is stored in cart summary")
    @Severity(SeverityLevel.NORMAL)
    @Story("Apply Discount")
    public void discountCodeStoredInCart() {
        apiClient.addItem(cartId, new ItemDTO("Item", 100.0, 1));
        apiClient.applyDiscount(cartId, DiscountCode.SAVE10.getCode());
        Assert.assertEquals(apiClient.getCart(cartId).getDiscountCode(), DiscountCode.SAVE10.getCode());
    }

    @Test(description = "Applying a second discount code replaces the first")
    @Severity(SeverityLevel.NORMAL)
    @Story("Apply Discount")
    public void replaceDiscountCode() {
        apiClient.addItem(cartId, new ItemDTO("Item", 100d, 1));
        apiClient.applyDiscount(cartId, DiscountCode.SAVE10.getCode());
        apiClient.applyDiscount(cartId, DiscountCode.SAVE20.getCode());
        CartModel cart = apiClient.getCart(cartId);
        Assert.assertEquals(cart.getDiscountCode(), DiscountCode.SAVE20.getCode());
        Assert.assertEquals(cart.getDiscount(), 20d);
    }

    @Test(description = "SAVE10: single item $100 x1 → discount = $10, total = $90")
    @Severity(SeverityLevel.CRITICAL)
    @Story("Discount Calculation")
    public void save10SingleItemCalculation() {
        apiClient.addItem(cartId, new ItemDTO("Item", 100d, 1));
        apiClient.applyDiscount(cartId, DiscountCode.SAVE10.getCode());
        CartModel cart = apiClient.getCart(cartId);
        Assert.assertEquals(cart.getSubtotal(), 100d);
        Assert.assertEquals(cart.getDiscount(), 10d);
        Assert.assertEquals(cart.getTotal(), 90d);
    }

    @Test(description = "SAVE20: Item $50 x2 → discount = $20, total = $80")
    @Severity(SeverityLevel.CRITICAL)
    @Story("Discount Calculation")
    public void save20SingleItemCalculation() {
        apiClient.addItem(cartId, new ItemDTO("Item", 50.0, 2));
        apiClient.applyDiscount(cartId, DiscountCode.SAVE20.getCode());
        CartModel cart = apiClient.getCart(cartId);
        Assert.assertEquals(cart.getSubtotal(), 100d);
        Assert.assertEquals(cart.getDiscount(), 20d);
        Assert.assertEquals(cart.getTotal(), 80d);
    }

    @Test(description = "HALF: Item $200 x1 → discount = $100, total = $100")
    @Severity(SeverityLevel.CRITICAL)
    @Story("Discount Calculation")
    public void halfSingleItemCalculation() {
        apiClient.addItem(cartId, new ItemDTO("Item", 200d, 1));
        apiClient.applyDiscount(cartId, DiscountCode.HALF.getCode());
        CartModel cart = apiClient.getCart(cartId);
        Assert.assertEquals(cart.getSubtotal(), 200d);
        Assert.assertEquals(cart.getDiscount(), 100d);
        Assert.assertEquals(cart.getTotal(), 100d);
    }

    @Test(description = "SAVE10: Discount for multiple items")
    @Severity(SeverityLevel.BLOCKER)
    @Story("Discount Calculation")
    public void save10multipleItemsDiscount() {
        apiClient.addItem(cartId, new ItemDTO("Item A", 100.0, 1));
        apiClient.addItem(cartId, new ItemDTO("Item B", 100.0, 1));
        apiClient.addItem(cartId, new ItemDTO("Item C", 100.0, 1));
        apiClient.applyDiscount(cartId, DiscountCode.SAVE10.getCode());
        CartModel cart = apiClient.getCart(cartId);
        Assert.assertEquals(cart.getSubtotal(), 300d);
        Assert.assertEquals(cart.getDiscount(), 30d);
        Assert.assertEquals(cart.getTotal(), 270d);
    }

    @Test(description = "SAVE20: Discount for multiple items")
    @Severity(SeverityLevel.BLOCKER)
    @Story("Discount Calculation")
    public void save20multipleItemsDiscount() {
        apiClient.addItem(cartId, new ItemDTO("Item A", 10.0, 3));
        apiClient.addItem(cartId, new ItemDTO("Item B", 10.0, 3));
        apiClient.addItem(cartId, new ItemDTO("Item C", 10.0, 4));
        apiClient.applyDiscount(cartId, DiscountCode.SAVE20.getCode());
        CartModel cart = apiClient.getCart(cartId);
        Assert.assertEquals(cart.getSubtotal(), 100d);
        Assert.assertEquals(cart.getDiscount(), 20d);
        Assert.assertEquals(cart.getTotal(), 80d);
    }

    @Test(description = "Invalid discount code")
    @Severity(SeverityLevel.CRITICAL)
    @Story("Discount Validation")
    public void invalidDiscountCode() {
        error = apiClient.applyDiscountRaw(cartId, "INVALID", HttpStatus.SC_BAD_REQUEST);
        Assert.assertEquals(error.getErrorMessage(), ErrorMessages.INVALID_DISCOUNT_CODE.getMessage());
    }

    @Test(description = "Empty discount code")
    @Severity(SeverityLevel.NORMAL)
    @Story("Discount Validation")
    public void emptyDiscountCode() {
        error = apiClient.applyDiscountRaw(cartId, "", HttpStatus.SC_BAD_REQUEST);
        Assert.assertEquals(error.getErrorMessage(), ErrorMessages.INVALID_DISCOUNT_CODE.getMessage());
    }

    @Test(description = "Lowercase discount code is rejected (case-sensitive)")
    @Severity(SeverityLevel.NORMAL)
    @Story("Discount Validation")
    public void lowercaseDiscountCodeRejected() {
        error = apiClient.applyDiscountRaw(cartId, DiscountCode.SAVE10.getCode().toLowerCase(), HttpStatus.SC_BAD_REQUEST);
        Assert.assertEquals(error.getErrorMessage(), ErrorMessages.INVALID_DISCOUNT_CODE.getMessage());
    }

    @Test(description = "Apply discount to non-existent cart")
    @Severity(SeverityLevel.NORMAL)
    @Story("Discount Validation")
    public void applyDiscountToNonExistentCart() {
        error = apiClient.applyDiscountRaw("non-existent-cart", DiscountCode.SAVE10.getCode(), HttpStatus.SC_NOT_FOUND);
        Assert.assertEquals(error.getErrorMessage(), ErrorMessages.CART_NOT_FOUND.getMessage());
    }

    @Test(description = "Apply discount to empty cart — code accepted, discount = 0")
    @Severity(SeverityLevel.NORMAL)
    @Story("Discount Calculation")
    public void applyDiscountToEmptyCart() {
        apiClient.applyDiscount(cartId, DiscountCode.SAVE10.getCode());
        CartModel cart = apiClient.getCart(cartId);
        Assert.assertEquals(cart.getDiscountCode(), DiscountCode.SAVE10.getCode());
        Assert.assertEquals(cart.getDiscount(), 0.0, 0.001);
        Assert.assertEquals(cart.getTotal(), 0.0, 0.001);
    }
}
