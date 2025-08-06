package com.inventory.exception;

/**
 * Excepción lanzada cuando ocurre un conflicto de concurrencia.
 * <p>
 * Esto sucede cuando dos operaciones intentan modificar el mismo
 * item simultáneamente y el control de versiones optimista
 * detecta el conflicto.
 */
public class ConcurrencyException extends RuntimeException {
    private final String itemId;
    private final Long expectedVersion;
    private final Long actualVersion;

    public ConcurrencyException(String itemId, Long expectedVersion, Long actualVersion) {
        super(String.format(
                "Conflicto de concurrencia detectado para item '%s'. " +
                        "Versión esperada: %d, versión actual: %d. " +
                        "El item fue modificado por otra transacción.",
                itemId, expectedVersion, actualVersion
        ));
        this.itemId = itemId;
        this.expectedVersion = expectedVersion;
        this.actualVersion = actualVersion;
    }

    public ConcurrencyException(String itemId, String message) {
        super(String.format("Conflicto de concurrencia para item '%s': %s", itemId, message));
        this.itemId = itemId;
        this.expectedVersion = null;
        this.actualVersion = null;
    }

    public String getItemId() {
        return itemId;
    }

    public Long getExpectedVersion() {
        return expectedVersion;
    }

    public Long getActualVersion() {
        return actualVersion;
    }
}