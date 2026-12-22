package com.nexabank.portal.model;

import java.io.Serializable;
import java.math.BigDecimal;

public class TransferRequest implements Serializable {
    private static final long serialVersionUID = 1L;
    private String fromAccount;
    private String toAccount;
    private BigDecimal amount;
    private String memo;

    public TransferRequest(String fromAccount, String toAccount, BigDecimal amount, String memo) {
        this.fromAccount = fromAccount;
        this.toAccount = toAccount;
        this.amount = amount;
        this.memo = memo;
    }

    public String getFromAccount() { return fromAccount; }
    public String getToAccount() { return toAccount; }
    public BigDecimal getAmount() { return amount; }
    public String getMemo() { return memo; }
}
