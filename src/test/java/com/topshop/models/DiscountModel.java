package com.topshop.models;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@JsonInclude(JsonInclude.Include.NON_NULL)
@Data
public class DiscountModel {
    @JsonProperty("message")
    private String message;
    @JsonProperty("discount")
    private String discount;
}

