package com.topshop.tests;

import com.topshop.base.BaseTest;
import com.topshop.base.ErrorMessages;
import com.topshop.inputs.ItemDTO;
import com.topshop.models.CartModel;
import com.topshop.models.ItemModel;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.restassured.path.json.JsonPath;
import org.apache.http.HttpStatus;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.Collections;
import java.util.Map;

@Epic("Shopping Cart")
@Feature("Cart Items")
@Test(groups = "API")
public class CartItemsTests extends BaseTest {

    private String cartId;

    @BeforeMethod
    public void setCartId() {
        this.cartId = createCartAndGetId();
    }

    //Adding Items — Positive

    @Test(description = "Add item with valid name, price, and quantity")
    @Severity(SeverityLevel.CRITICAL)
    public void addValidItem() {
        ItemModel item = apiClient.addItem(cartId, new ItemDTO("Laptop", 999.99, 1));
        Assert.assertNotNull(item.getId());
        Assert.assertEquals(item.getName(), "Laptop");
        Assert.assertEquals(item.getPrice(), 999.99);
        Assert.assertEquals(item.getQuantity(), 1);
    }

    @Test(description = "Added item. Item appears in a cart with correct subtotal")
    @Severity(SeverityLevel.CRITICAL)
    public void addedItemAppearsInCart() {
        apiClient.addItem(cartId, new ItemDTO("Phone", 499.99, 2));
        CartModel cart = apiClient.getCart(cartId);
        Assert.assertEquals(cart.getItems().size(), 1);
        Assert.assertEquals(cart.getItems().get(0).getName(), "Phone");
        Assert.assertEquals(cart.getItems().get(0).getPrice(), 499.99);
        Assert.assertEquals(cart.getItems().get(0).getQuantity(), 2);
        Assert.assertEquals(cart.getItems().get(0).getSubtotal(), 999.98);
        Assert.assertEquals(cart.getSubtotal(), 999.98);
        Assert.assertEquals(cart.getTotal(), 999.98);
    }

    @Test(description = "Add multiple items. All items appear with correct subtotal")
    @Severity(SeverityLevel.CRITICAL)
    public void addMultipleItems() {
        apiClient.addItem(cartId, new ItemDTO("Item A", 10, 1));
        apiClient.addItem(cartId, new ItemDTO("Item B", 20, 2));
        CartModel cart = apiClient.getCart(cartId);
        Assert.assertEquals(cart.getItems().size(), 2);
        Assert.assertEquals(cart.getSubtotal(), 50d);
        Assert.assertEquals(cart.getTotal(), 50d);
    }

    @Test(description = "Add item with decimal price")
    @Severity(SeverityLevel.NORMAL)
    public void addItemWithDecimalPrice() {
        double itemPrice = 1.99;
        int itemQuantity = 3;
        apiClient.addItem(cartId, new ItemDTO("Candy", itemPrice, itemQuantity));
        Assert.assertEquals(apiClient.getCart(cartId).getItems().get(0).getSubtotal(), itemPrice * itemQuantity);
    }

    @Test(description = "Add item with price = 0.00 (free item)")
    @Severity(SeverityLevel.NORMAL)
    public void addFreeItem() {
        apiClient.addItem(cartId, new ItemDTO("Free Sample", 0d, 1));
        CartModel cart = apiClient.getCart(cartId);
        Assert.assertEquals(cart.getItems().get(0).getSubtotal(), 0d);
        Assert.assertEquals(cart.getTotal(), 0d);
    }

    //Adding Items — Negative

    @Test(description = "Add item with missing name")
    @Severity(SeverityLevel.CRITICAL)
    public void addItemMissingName() {
        JsonPath response = apiClient.addItemRaw(cartId,
                Map.of("price", 10d, "quantity", 1),
                HttpStatus.SC_BAD_REQUEST);
        Assert.assertEquals(response.getString(ERROR_PATH), ErrorMessages.INVALID_ITEM_NAME.getMessage());
    }

    @Test(description = "Add item with empty name")
    @Severity(SeverityLevel.NORMAL)
    public void addItemEmptyName() {
        JsonPath response = apiClient.addItemRaw(cartId,
                Map.of("name", "", "price", 10.0, "quantity", 1),
                HttpStatus.SC_BAD_REQUEST);
        Assert.assertEquals(response.getString(ERROR_PATH), ErrorMessages.INVALID_ITEM_NAME.getMessage());
    }

    @Test(description = "Add item with numeric name")
    @Severity(SeverityLevel.NORMAL)
    public void addItemNumericName() {
        JsonPath response = apiClient.addItemRaw(cartId,
                Map.of("name", 12345, "price", 10.0, "quantity", 1),
                HttpStatus.SC_BAD_REQUEST);
        Assert.assertEquals(response.getString(ERROR_PATH), ErrorMessages.INVALID_ITEM_NAME.getMessage());
    }

    @Test(description = "Add item with missing price")
    @Severity(SeverityLevel.CRITICAL)
    public void addItemMissingPrice() {
        JsonPath response = apiClient.addItemRaw(cartId,
                Map.of("name", "Item", "quantity", 1),
                HttpStatus.SC_BAD_REQUEST);
        Assert.assertEquals(response.getString(ERROR_PATH), ErrorMessages.INVALID_PRICE.getMessage());
    }

    @Test(description = "Add item with negative price")
    @Severity(SeverityLevel.CRITICAL)
    public void addItemNegativePrice() {
        JsonPath response = apiClient.addItemExpect(cartId,
                new ItemDTO("Item", -5.0, 1),
                HttpStatus.SC_BAD_REQUEST);
        Assert.assertEquals(response.getString(ERROR_PATH), ErrorMessages.INVALID_PRICE.getMessage());
    }

    @Test(description = "Add item with string price")
    @Severity(SeverityLevel.NORMAL)
    public void addItemStringPrice() {
        JsonPath response = apiClient.addItemRaw(cartId,
                Map.of("name", "Item", "price", "ten", "quantity", 1),
                HttpStatus.SC_BAD_REQUEST);
        Assert.assertEquals(response.getString(ERROR_PATH), ErrorMessages.INVALID_PRICE.getMessage());
    }

    @Test(description = "Add item with missing quantity")
    @Severity(SeverityLevel.CRITICAL)
    public void addItemMissingQuantity() {
        JsonPath response = apiClient.addItemRaw(cartId,
                Map.of("name", "Item", "price", 10.0),
                HttpStatus.SC_BAD_REQUEST);
        Assert.assertEquals(response.getString(ERROR_PATH), ErrorMessages.INVALID_QUANTITY.getMessage());
    }

    @Test(description = "Add item with quantity = 0")
    @Severity(SeverityLevel.CRITICAL)
    public void addItemZeroQuantity() {
        JsonPath response = apiClient.addItemExpect(cartId,
                new ItemDTO("Item", 10.0, 0),
                HttpStatus.SC_BAD_REQUEST);
        Assert.assertEquals(response.getString(ERROR_PATH), ErrorMessages.INVALID_QUANTITY.getMessage());
    }

    @Test(description = "Add item with negative quantity")
    @Severity(SeverityLevel.NORMAL)
    public void addItemNegativeQuantity() {
        JsonPath response = apiClient.addItemExpect(cartId,
                new ItemDTO("Item", 10.0, -1),
                HttpStatus.SC_BAD_REQUEST);
        Assert.assertEquals(response.getString(ERROR_PATH), ErrorMessages.INVALID_QUANTITY.getMessage());
    }

    @Test(description = "Add item with string quantity")
    @Severity(SeverityLevel.NORMAL)
    public void addItemStringQuantity() {
        JsonPath response = apiClient.addItemRaw(cartId,
                Map.of("name", "Item", "price", 10.0, "quantity", "five"),
                HttpStatus.SC_BAD_REQUEST);
        Assert.assertEquals(response.getString(ERROR_PATH), ErrorMessages.INVALID_QUANTITY.getMessage());
    }

    @Test(description = "Add item with double quantity")
    @Severity(SeverityLevel.NORMAL)
    public void addItemDoubleQuantity() {
        JsonPath response = apiClient.addItemRaw(cartId,
                Map.of("name", "Item", "price", 10.0, "quantity", 1.99),
                HttpStatus.SC_BAD_REQUEST);
        Assert.assertEquals(response.getString(ERROR_PATH), ErrorMessages.INVALID_QUANTITY.getMessage());
    }

    @Test(description = "Add item to non-existent cart")
    @Severity(SeverityLevel.CRITICAL)
    public void addItemToNonExistentCart() {
        JsonPath response = apiClient.addItemExpect("non-existent-cart",
                new ItemDTO("Item", 10.0, 1),
                HttpStatus.SC_NOT_FOUND);
        Assert.assertEquals(response.getString(ERROR_PATH), ErrorMessages.CART_NOT_FOUND.getMessage());
    }

    @Test(description = "Add item with empty body")
    @Severity(SeverityLevel.NORMAL)
    public void addItemEmptyBody() {
        apiClient.addItemRaw(cartId, Collections.emptyMap(), HttpStatus.SC_BAD_REQUEST);
    }

    // Removing Items

    @Test(description = "Remove existing item")
    @Severity(SeverityLevel.CRITICAL)
    public void removeExistingItem() {
        String itemId = addItemAndGetId(cartId, "Remove", 15.0, 1);
        apiClient.deleteItem(cartId, itemId);
        CartModel cart = apiClient.getCart(cartId);
        Assert.assertTrue(cart.getItems().isEmpty());
        Assert.assertEquals(cart.getSubtotal(), 0d);
        Assert.assertEquals(cart.getTotal(), 0d);
    }

    @Test(description = "Cart totals update after item removal")
    @Severity(SeverityLevel.CRITICAL)
    public void totalsUpdateAfterRemoval() {
        String itemId = addItemAndGetId(cartId, "Item A", 10.0, 1);
        addItemAndGetId(cartId, "Item B", 20.0, 1);
        apiClient.deleteItem(cartId, itemId);
        CartModel cart = apiClient.getCart(cartId);
        Assert.assertEquals(cart.getItems().size(), 1);
        Assert.assertEquals(cart.getSubtotal(), 20.0);
        Assert.assertEquals(cart.getTotal(), 20.0);
    }

    @Test(description = "Remove non-existent item")
    @Severity(SeverityLevel.NORMAL)
    public void removeNonExistentItem() {
        JsonPath response = apiClient.deleteItemExpect(cartId, "non-existent-item-id", HttpStatus.SC_NOT_FOUND);
        Assert.assertEquals(response.getString(ERROR_PATH), ErrorMessages.ITEM_NOT_FOUND.getMessage());
    }

    @Test(description = "Remove item from non-existent cart")
    @Severity(SeverityLevel.NORMAL)
    public void removeItemFromNonExistentCart() {
        JsonPath response = apiClient.deleteItemExpect("non-existent-cart", "Item", HttpStatus.SC_NOT_FOUND);
        Assert.assertEquals(response.getString(ERROR_PATH), ErrorMessages.CART_NOT_FOUND.getMessage());
    }

    @Test(description = "Delete same item returns valid status")
    @Severity(SeverityLevel.NORMAL)
    public void deleteSameItem() {
        String itemId = addItemAndGetId(cartId, "Item", 10.0, 1);
        apiClient.deleteItem(cartId, itemId);
        JsonPath response = apiClient.deleteItemExpect(cartId, itemId, HttpStatus.SC_NOT_FOUND);
        Assert.assertEquals(response.getString(ERROR_PATH), ErrorMessages.ITEM_NOT_FOUND.getMessage());
    }
}
