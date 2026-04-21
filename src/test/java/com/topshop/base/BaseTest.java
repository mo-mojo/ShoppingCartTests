package com.topshop.base;

import com.topshop.TestListener;
import com.topshop.client.ApiClient;
import com.topshop.inputs.ItemDTO;
import io.qameta.allure.testng.AllureTestNg;
import org.testng.annotations.Listeners;

@Listeners({AllureTestNg.class, TestListener.class})
public abstract class BaseTest {

    protected static final String ERROR_PATH = "error";
    protected static final String DISCOUNT_APPLIED = "Discount code applied";

    protected ApiClient apiClient = new ApiClient();

    /**
     * Helper: creates a new cart and returns the cartId.
     */
    protected String createCartAndGetId() {
        return apiClient.createCart().getCartId();
    }

    /**
     * Helper: adds an item and returns the item id.
     */
    protected String addItemAndGetId(String cartId, String name, double price, int quantity) {
        return apiClient.addItem(cartId, new ItemDTO(name, price, quantity)).getId();
    }
}
