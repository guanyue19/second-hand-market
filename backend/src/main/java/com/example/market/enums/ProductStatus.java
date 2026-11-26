package com.example.market.enums;

import lombok.Getter;

@Getter
public enum ProductStatus {
    PENDING(0, "待审核"),
    ON_SALE(1, "已发布"),
    LOCKED(2, "锁定"),
    OFF(3, "已下架"),
    SOLD(4, "交易完成"),
    RETURNED(5, "退货");

    private final int code;
    private final String desc;

    ProductStatus(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
