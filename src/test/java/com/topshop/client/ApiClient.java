package com.topshop.client;

import com.topshop.configs.Config;
import com.topshop.inputs.ItemDTO;
import com.topshop.models.*;
import io.qameta.allure.Step;
import io.restassured.http.ContentType;
import io.restassured.path.json.JsonPath;
import org.apache.http.HttpStatus;

import java.util.Map;

public class ApiClient extends TestRunner {

    @Step("System health check")
    public JsonPath healthCheck() {
        return getResource(
                initSpec(ContentType.JSON),
                Config.getBaseUrl() + "/health",
                HttpStatus.SC_OK);
    }

    @Step("Create a new cart")
    public CartModel createCart() {
        return postResource(
                initSpec(ContentType.JSON),
                Config.getBaseUrl() + "/cart",
                HttpStatus.SC_CREATED)
                .getObject("", CartModel.class);
    }

    @Step("Get cart: {cartId}")
    public CartModel getCart(String cartId) {
        return getResource(
                initSpec(ContentType.JSON),
                Config.getBaseUrl() + "/cart/" + cartId,
                HttpStatus.SC_OK)
                .getObject("", CartModel.class);
    }

    @Step("Get cart expecting status {statusCode}: {cartId}")
    public ErrorModel getCart(String cartId, int statusCode) {
        return getResource(
                initSpec(ContentType.JSON),
                Config.getBaseUrl() + "/cart/" + cartId,
                statusCode)
                .getObject("", ErrorModel.class);
    }

    @Step("Add item to cart: {cartId}")
    public ItemModel addItem(String cartId, ItemDTO item) {
        return postResource(
                initSpec(ContentType.JSON),
                Config.getBaseUrl() + "/cart/" + cartId + "/items",
                HttpStatus.SC_CREATED,
                item)
                .getObject("", ItemModel.class);
    }

    @Step("Add item to cart expecting status {statusCode}: {cartId}")
    public JsonPath addItemExpect(String cartId, ItemDTO item, int statusCode) {
        return postResource(
                initSpec(ContentType.JSON),
                Config.getBaseUrl() + "/cart/" + cartId + "/items",
                statusCode,
                item);
    }

    @Step("Add item to cart with raw body: {cartId}")
    public JsonPath addItemRaw(String cartId, Map<String, Object> body, int statusCode) {
        return postResource(
                initSpec(ContentType.JSON),
                Config.getBaseUrl() + "/cart/" + cartId + "/items",
                statusCode,
                body);
    }

    @Step("Delete item {itemId} from cart {cartId}")
    public void deleteItem(String cartId, String itemId) {
        deleteResourceNoContent(
                initSpec(ContentType.JSON),
                Config.getBaseUrl() + "/cart/" + cartId + "/items/" + itemId,
                HttpStatus.SC_NO_CONTENT);
    }

    @Step("Delete item {itemId} from cart {cartId} expecting status {statusCode}")
    public JsonPath deleteItemExpect(String cartId, String itemId, int statusCode) {
        return deleteResource(
                initSpec(ContentType.JSON),
                Config.getBaseUrl() + "/cart/" + cartId + "/items/" + itemId,
                statusCode);
    }

    @Step("Apply discount code '{code}' to cart {cartId}")
    public DiscountModel applyDiscount(String cartId, String code) {
        return postResource(
                initSpec(ContentType.JSON),
                Config.getBaseUrl() + "/cart/" + cartId + "/discount",
                HttpStatus.SC_OK,
                Map.of("code", code))
                .getObject("", DiscountModel.class);
    }

    @Step("Apply discount code '{code}' to cart {cartId} expecting status {statusCode}")
    public ErrorModel applyDiscountRaw(String cartId, String code, int statusCode) {
        return postResource(
                initSpec(ContentType.JSON),
                Config.getBaseUrl() + "/cart/" + cartId + "/discount",
                statusCode,
                Map.of("code", code))
                .getObject("", ErrorModel.class);
    }

}
