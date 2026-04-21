package com.topshop.tests;

import com.topshop.base.BaseTest;
import com.topshop.base.ErrorMessages;
import com.topshop.inputs.ItemDTO;
import com.topshop.models.CartModel;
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
@Feature("Cart Management")
@Test(groups = "API")
public class CartTests extends BaseTest {

    private String cartId;

    @BeforeMethod
    public void setCartId() {
        this.cartId = createCartAndGetId();
    }

    @Test(description = "Created cart has a valid UUID as cartId")
    @Severity(SeverityLevel.CRITICAL)
    @Story("Create Cart")
    public void createCartReturnsValidUUID() {
        Assert.assertTrue(
                cartId.matches("^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$"),
                "cartId should be a valid UUID"
        );
    }

    @Test(description = "Each created cart receives a unique ID")
    @Severity(SeverityLevel.CRITICAL)
    @Story("Create Cart")
    public void eachCartGetsUniqueId() {
        Assert.assertNotEquals(cartId, createCartAndGetId(), "Cart IDs should be unique");
    }

    @Test(description = "Newly created cart is empty")
    @Severity(SeverityLevel.CRITICAL)
    @Story("Get Cart")
    public void newCartIsEmpty() {
        CartModel cart = apiClient.getCart(cartId);
        Assert.assertTrue(cart.getItems().isEmpty(), "New cart should have no items");
        Assert.assertEquals(cart.getSubtotal(), 0d);
        Assert.assertEquals(cart.getDiscount(), 0d);
        Assert.assertEquals(cart.getTotal(), 0d);
    }

    @Test(description = "New cart has no discount code applied")
    @Severity(SeverityLevel.NORMAL)
    @Story("Get Cart")
    public void newCartHasNoDiscountCode() {
        CartModel cart = apiClient.getCart(cartId);
        Assert.assertNull(cart.getDiscountCode(), "New cart should have no discount code");
    }

    @Test(description = "Cart data is isolated")
    @Severity(SeverityLevel.CRITICAL)
    @Story("Cart Isolation")
    public void cartDataIsIsolated() {
        apiClient.addItem(cartId, new ItemDTO("Default Item", 0.99, 5));
        Assert.assertEquals(apiClient.getCart(cartId).getItems().size(), 1);
        Assert.assertEquals(apiClient.getCart(createCartAndGetId()).getItems().size(), 0);
    }

    @Test(description = "Read non-existent cart returns an error")
    @Severity(SeverityLevel.CRITICAL)
    @Story("Get Cart")
    public void getNonExistentCartReturns404() {
        ErrorModel error = apiClient.getCart("non-existent-cart", HttpStatus.SC_NOT_FOUND);
        Assert.assertEquals(error.getErrorMessage(), ErrorMessages.CART_NOT_FOUND.getMessage());
    }
}
