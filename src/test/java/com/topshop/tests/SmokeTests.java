package com.topshop.tests;

import com.topshop.base.BaseTest;
import com.topshop.inputs.DiscountCode;
import com.topshop.inputs.ItemDTO;
import com.topshop.models.CartModel;
import com.topshop.models.DiscountModel;
import com.topshop.models.ItemModel;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.testng.Assert;
import org.testng.annotations.Test;

@Epic("Shopping Cart")
@Feature("Smoke Tests")
@Test(groups = "API")
public class SmokeTests extends BaseTest {

    private CartModel cart;

    @Test(description = "GET. Application is running")
    @Severity(SeverityLevel.BLOCKER)
    public void systemHealthTest() {
        Assert.assertEquals(apiClient.healthCheck().getString("status"), "ok");
    }

    @Test(description = "POST. Create a new cart")
    @Severity(SeverityLevel.BLOCKER)
    public void createCartTest() {
        cart = apiClient.createCart();
        Assert.assertNotNull(cart);
        Assert.assertNotNull(cart.getCartId());
        Assert.assertFalse(cart.getCartId().isEmpty());
    }

    @Test(description = "GET. Cart details")
    @Severity(SeverityLevel.BLOCKER)
    public void getCartTest() {
        cart = apiClient.getCart(createCartAndGetId());
        Assert.assertNotNull(cart);
        Assert.assertNotNull(cart.getItems());
    }

    @Test(description = "POST. Add an Item")
    @Severity(SeverityLevel.BLOCKER)
    public void addItemTest() {
        ItemModel item = apiClient.addItem(createCartAndGetId(),
                new ItemDTO("Test Item", 10d, 1));
        Assert.assertNotNull(item.getId());
        Assert.assertEquals(item.getName(), "Test Item");
    }

    @Test(description = "DELETE. Remove an Item")
    @Severity(SeverityLevel.BLOCKER)
    public void deleteItemTest() {
        String cartId = createCartAndGetId();
        String itemId = addItemAndGetId(cartId, "Item to Delete", 5.0, 1);
        apiClient.deleteItem(cartId, itemId);
    }

    @Test(description = "POST. Apply a discount")
    @Severity(SeverityLevel.BLOCKER)
    public void applyDiscountTest() {
        DiscountModel response = apiClient.applyDiscount(createCartAndGetId(), DiscountCode.SAVE10.getCode());
        Assert.assertEquals(response.getMessage(), DISCOUNT_APPLIED);
    }
}
