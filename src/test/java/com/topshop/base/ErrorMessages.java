package com.topshop.base;

import lombok.Getter;

@Getter
public enum ErrorMessages {

    CART_NOT_FOUND("Cart not found"),
    ITEM_NOT_FOUND("Item not found"),
    INVALID_ITEM_NAME("Invalid item name"),
    INVALID_PRICE("Invalid price"),
    INVALID_QUANTITY("Invalid quantity"),
    INVALID_DISCOUNT_CODE("Invalid discount code");

    private final String message;

    ErrorMessages(String message) {
        this.message = message;
    }

    @Override
    public String toString() {
        return message;
    }
}

