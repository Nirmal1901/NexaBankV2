package com.nexabank.portal.model;

public class Beneficiary {
    private final String id;
    private final String owner;
    private final String name;
    private final String accountNumber;

    public Beneficiary(String id, String owner, String name, String accountNumber) {
        this.id = id; this.owner = owner; this.name = name; this.accountNumber = accountNumber;
    }
    public String getId() { return id; }
    public String getOwner() { return owner; }
    public String getName() { return name; }
    public String getAccountNumber() { return accountNumber; }
}
