package com.example.market;

import com.example.market.enums.FeeRate;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FeeRateTest {

    @Test
    void feeRateByLevel() {
        assertEquals(new BigDecimal("0.001"), FeeRate.of(1));
        assertEquals(new BigDecimal("0.002"), FeeRate.of(2));
        assertEquals(new BigDecimal("0.005"), FeeRate.of(3));
        assertEquals(new BigDecimal("0.0075"), FeeRate.of(4));
        assertEquals(new BigDecimal("0.01"), FeeRate.of(5));
    }

    @Test
    void unknownLevelFallsBackToLevelOne() {
        assertEquals(new BigDecimal("0.001"), FeeRate.of(99));
        assertEquals(new BigDecimal("0.001"), FeeRate.of(null));
    }
}
