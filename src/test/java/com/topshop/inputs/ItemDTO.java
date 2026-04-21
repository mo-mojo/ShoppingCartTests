package com.topshop.inputs;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@JsonInclude(JsonInclude.Include.NON_NULL)
@Data
public class ItemDTO {
    @JsonProperty("name")
    private String name;
    @JsonProperty("price")
    private double price;
    @JsonProperty("quantity")
    private int quantity;

    public ItemDTO(String itemName, double itemPrice, int quantity) {
        this.name = itemName;
        this.price = itemPrice;
        this.quantity = quantity;
    }
}
