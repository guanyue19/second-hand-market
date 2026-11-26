package com.example.market.enums;

import lombok.Getter;

@Getter
public enum Role {
    USER(1, "普通用户"),
    MERCHANT(2, "商家"),
    ADMIN(3, "管理员");

    private final int code;
    private final String desc;

    Role(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
