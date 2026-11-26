package com.example.market.enums;

import lombok.Getter;

@Getter
public enum WalletType {
    RECHARGE(1, "充值"),
    FREEZE(2, "消费冻结"),
    INCOME(3, "货款收入"),
    REFUND(4, "退款"),
    FEE(5, "手续费");

    private final int code;
    private final String desc;

    WalletType(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
