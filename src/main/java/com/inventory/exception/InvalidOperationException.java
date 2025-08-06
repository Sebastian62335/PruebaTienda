package com.inventory.exception;

/**
 * Excepción lanzada cuando se intenta realizar una operación inválida.
 */
public class InvalidOperationException extends RuntimeException {
    private final String operation;
    private final String reason;

    public InvalidOperationException(String operation, String reason) {
        super(String.format("Operación inválida '%s': %s", operation, reason));
        this.operation = operation;
        this.reason = reason;
    }

    public String getOperation() {
        return operation;
    }

    public String getReason() {
        return reason;
    }
}
