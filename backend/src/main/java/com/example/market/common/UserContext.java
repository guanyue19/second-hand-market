package com.example.market.common;

import lombok.AllArgsConstructor;
import lombok.Data;

public class UserContext {

    private static final ThreadLocal<CurrentUser> HOLDER = new ThreadLocal<>();

    public static void set(Long userId, Integer role) {
        HOLDER.set(new CurrentUser(userId, role));
    }

    public static Long userId() {
        CurrentUser u = HOLDER.get();
        return u == null ? null : u.userId;
    }

    public static Integer role() {
        CurrentUser u = HOLDER.get();
        return u == null ? null : u.role;
    }

    public static void clear() {
        HOLDER.remove();
    }

    @Data
    @AllArgsConstructor
    public static class CurrentUser {
        private Long userId;
        private Integer role;
    }
}
