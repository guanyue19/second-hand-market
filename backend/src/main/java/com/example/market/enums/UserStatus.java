package com.example.market.enums;

import lombok.Getter;

@Getter
public enum UserStatus {
    PENDING(0, "待审核"),
    NORMAL(1, "正常"),
    BANNED(2, "封禁");

    private final int code;
    private final String desc;

    UserStatus(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
