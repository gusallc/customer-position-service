package com.gustavo.chiclla.customerposition.exception;

/**
 * Java 21: compact constructor style — extends RuntimeException with message formatting.
 */
public class DebtorPositionNotFoundException extends RuntimeException {

    private final String identifier;

    public DebtorPositionNotFoundException(String identifier) {
        super("No debtor position found for: %s".formatted(identifier));
        this.identifier = identifier;
    }

    public String getIdentifier() {
        return identifier;
    }
}
