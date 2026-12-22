package com.nexabank.portal.service;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Transfer fee table. Used by the ledger, statements and reports. */
public class FeeCalculator {
    public BigDecimal feeFor(BigDecimal amount) {
        return tier(amount).multiply(amount).setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal tier(BigDecimal amount) {
        if (amount.compareTo(new BigDecimal("1000")) < 0) {
            return new BigDecimal("0.0100");
        }
        if (amount.compareTo(new BigDecimal("10000")) < 0) {
            return new BigDecimal("0.0075");
        }
        return new BigDecimal("0.0050");
    }

    public boolean isExempt(String accountType) {
        return "PREMIUM".equals(accountType);
    }
}
