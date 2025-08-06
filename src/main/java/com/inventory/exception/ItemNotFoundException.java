package com.inventory.exception;

/**
 * Excepción lanzada cuando un item no es encontrado en el inventario.
 */
public class ItemNotFoundException extends RuntimeException {
    private final String itemId;

    public ItemNotFoundException(String itemId) {
        super(String.format("Item con ID '%s' no encontrado en el inventario", itemId));
        this.itemId = itemId;
    }

    public String getItemId() {
        return itemId;
    }
}