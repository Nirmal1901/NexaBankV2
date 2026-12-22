package com.nexabank.portal.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class FeeCalculatorTest {
    private final FeeCalculator fees = new FeeCalculator();

    @Test
    void smallTransfersPayOnePercent() {
        assertEquals(new BigDecimal("5.00"), fees.feeFor(new BigDecimal("500")));
    }

    @Test
    void largeTransfersPayHalfAPercent() {
        assertEquals(new BigDecimal("100.00"), fees.feeFor(new BigDecimal("20000")));
    }

    @Test
    void premiumAccountsAreExempt() {
        assertTrue(fees.isExempt("PREMIUM"));
    }
}
