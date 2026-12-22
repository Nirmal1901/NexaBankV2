package com.nexabank.portal.exception;

public class FraudSuspectedException extends PortalException {
    public FraudSuspectedException(String reason) { super("Transfer held for review: " + reason); }
}
