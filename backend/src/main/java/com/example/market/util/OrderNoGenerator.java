package com.example.market.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ThreadLocalRandom;

public final class OrderNoGenerator {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS");

    private OrderNoGenerator() {
    }

    public static String next() {
        return FMT.format(LocalDateTime.now())
                + ThreadLocalRandom.current().nextInt(1000, 10000);
    }
}
