package com.nexabank.portal.exception;

/** Base type for every business error the portal raises on purpose. */
public class PortalException extends RuntimeException {
    public PortalException(String message) { super(message); }
    public PortalException(String message, Throwable cause) { super(message, cause); }
}
