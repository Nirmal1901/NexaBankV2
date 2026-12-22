package com.nexabank.portal.model;

import java.math.BigDecimal;
import java.time.Instant;

public class Transaction {
    private final String id;
    private final String fromAccount;
    private final String toAccount;
    private final BigDecimal amount;
    private final BigDecimal fee;
    private final String status;
    private final Instant createdAt;

    public Transaction(String id, String fromAccount, String toAccount, BigDecimal amount, BigDecimal fee, String status, Instant createdAt) {
        this.id = id; this.fromAccount = fromAccount; this.toAccount = toAccount;
        this.amount = amount; this.fee = fee; this.status = status; this.createdAt = createdAt;
    }
    public String getId() { return id; }
    public String getFromAccount() { return fromAccount; }
    public String getToAccount() { return toAccount; }
    public BigDecimal getAmount() { return amount; }
    public BigDecimal getFee() { return fee; }
    public String getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
}
