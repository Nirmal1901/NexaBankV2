package com.nexabank.portal.model;

import java.math.BigDecimal;

public class Card {
    private final String cardId;
    private final String owner;
    private final String last4;
    private final String status;
    private final BigDecimal dailyLimit;

    public Card(String cardId, String owner, String last4, String status, BigDecimal dailyLimit) {
        this.cardId = cardId; this.owner = owner; this.last4 = last4; this.status = status; this.dailyLimit = dailyLimit;
    }
    public String getCardId() { return cardId; }
    public String getOwner() { return owner; }
    public String getLast4() { return last4; }
    public String getStatus() { return status; }
    public BigDecimal getDailyLimit() { return dailyLimit; }
}
