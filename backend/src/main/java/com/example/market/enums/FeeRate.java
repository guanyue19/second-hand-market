package com.example.market.enums;

import lombok.Getter;

import java.math.BigDecimal;

@Getter
public enum FeeRate {
    L1(1, "0.001"),
    L2(2, "0.002"),
    L3(3, "0.005"),
    L4(4, "0.0075"),
    L5(5, "0.01");

    private final int level;
    private final BigDecimal rate;

    FeeRate(int level, String rate) {
        this.level = level;
        this.rate = new BigDecimal(rate);
    }

    public static BigDecimal of(Integer level) {
        if (level == null) {
            return L1.rate;
        }
        for (FeeRate f : values()) {
            if (f.level == level) {
                return f.rate;
            }
        }
        return L1.rate;
    }
}
