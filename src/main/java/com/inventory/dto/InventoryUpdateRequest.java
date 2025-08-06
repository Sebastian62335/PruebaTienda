package com.inventory.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/**
 * DTO para solicitudes de actualización de inventario.
 * <p>
 * Representa una operación de entrada (IN) o salida (OUT) de stock
 * que puede ser enviada por cualquier tienda del sistema distribuido.
 */
public class InventoryUpdateRequest {

    /**
     * Identificador único del item a actualizar.
     */
    @NotBlank(message = "Item ID es requerido")
    private String itemId;

    /**
     * Cantidad a modificar en el inventario.
     * Debe ser positiva independientemente de la operación.
     */
    @NotNull(message = "Cantidad es requerida")
    @Min(value = 1, message = "La cantidad debe ser mayor a 0")
    private Integer quantity;

    /**
     * Tipo de operación a realizar:
     * - "IN": Entrada de stock (compra, devolución, etc.)
     * - "OUT": Salida de stock (venta, transferencia, etc.)
     */
    @NotBlank(message = "Operación es requerida")
    @Pattern(regexp = "^(IN|OUT)$", message = "Operación debe ser 'IN' o 'OUT'")
    private String operation;

    // Constructores
    public InventoryUpdateRequest() {
    }

    public InventoryUpdateRequest(String itemId, Integer quantity, String operation) {
        this.itemId = itemId;
        this.quantity = quantity;
        this.operation = operation;
    }

    // Getters y Setters
    public String getItemId() {
        return itemId;
    }

    public void setItemId(String itemId) {
        this.itemId = itemId;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public String getOperation() {
        return operation;
    }

    public void setOperation(String operation) {
        this.operation = operation;
    }

    @Override
    public String toString() {
        return "InventoryUpdateRequest{" +
                "itemId='" + itemId + '\'' +
                ", quantity=" + quantity +
                ", operation='" + operation + '\'' +
                '}';
    }
}