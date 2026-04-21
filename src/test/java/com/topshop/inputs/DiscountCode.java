package com.topshop.inputs;

import lombok.Getter;

@Getter
public enum DiscountCode {

    SAVE10("SAVE10", "10%", 0.10),
    SAVE20("SAVE20", "20%", 0.20),
    HALF("HALF", "50%", 0.50);

    private final String code;
    private final String label;
    private final double rate;

    DiscountCode(String code, String label, double rate) {
        this.code = code;
        this.label = label;
        this.rate = rate;
    }

    @Override
    public String toString() {
        return code;
    }
}

