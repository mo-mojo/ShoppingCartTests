package com.topshop.models;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@Data
public class CartModel {
    @JsonProperty("cartId")
    private String cartId;
    @JsonProperty("items")
    private List<ItemModel> items;
    @JsonProperty("subtotal")
    private double subtotal;
    @JsonProperty("discountCode")
    private String discountCode;
    @JsonProperty("discount")
    private double discount;
    @JsonProperty("total")
    private double total;
}
