package com.example.market.enums;

import lombok.Getter;

@Getter
public enum OrderStatus {
    WAIT_RECEIVE(0, "待收货"),
    FINISHED(1, "已完成"),
    REFUNDING(2, "退货中"),
    REFUNDED(3, "已退货");

    private final int code;
    private final String desc;

    OrderStatus(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
