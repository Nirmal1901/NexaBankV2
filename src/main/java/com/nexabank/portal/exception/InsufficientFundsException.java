package com.nexabank.portal.exception;

public class InsufficientFundsException extends PortalException {
    public InsufficientFundsException(String accountId) { super("Insufficient funds in " + accountId); }
}
