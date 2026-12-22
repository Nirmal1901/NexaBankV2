package com.nexabank.portal.model;

import java.io.Serializable;
import java.math.BigDecimal;

public class Account implements Serializable {
    private static final long serialVersionUID = 1L;
    private String accountId;
    private String ownerUsername;
    private String accountType;
    private BigDecimal balance;
    private boolean active;

    public Account(String accountId, String ownerUsername, String accountType, BigDecimal balance, boolean active) {
        this.accountId = accountId;
        this.ownerUsername = ownerUsername;
        this.accountType = accountType;
        this.balance = balance;
        this.active = active;
    }

    public String getAccountId() { return accountId; }
    public String getOwnerUsername() { return ownerUsername; }
    public String getAccountType() { return accountType; }
    public BigDecimal getBalance() { return balance; }
    public void setBalance(BigDecimal balance) { this.balance = balance; }
    public boolean isActive() { return active; }
}
