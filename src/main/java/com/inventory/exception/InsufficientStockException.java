package com.inventory.exception;

/**
 * Excepción lanzada cuando no hay suficiente stock para una operación.
 */
public class InsufficientStockException extends RuntimeException {
    private final String itemId;
    private final Integer requestedQuantity;
    private final Integer availableStock;

    public InsufficientStockException(String itemId, Integer requestedQuantity, Integer availableStock) {
        super(String.format(
                "Stock insuficiente para item '%s'. " +
                        "Solicitado: %d, disponible: %d",
                itemId, requestedQuantity, availableStock
        ));
        this.itemId = itemId;
        this.requestedQuantity = requestedQuantity;
        this.availableStock = availableStock;
    }

    public String getItemId() {
        return itemId;
    }

    public Integer getRequestedQuantity() {
        return requestedQuantity;
    }

    public Integer getAvailableStock() {
        return availableStock;
    }
}

