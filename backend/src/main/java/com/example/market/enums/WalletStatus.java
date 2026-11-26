package com.example.market.enums;

import lombok.Getter;

@Getter
public enum WalletStatus {
    FROZEN(0, "冻结"),
    AVAILABLE(1, "可用");

    private final int code;
    private final String desc;

    WalletStatus(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
