package com.inventory.dto;


/**
 * DTO para eventos internos del sistema.
 * <p>
 * Representa actualizaciones generadas por el simulador de tiendas
 * que se procesan de forma asíncrona a través de la cola de eventos.
 */
public class InventoryUpdateEvent {

    private String storeId;
    private String itemId;
    private Integer quantity;
    private String operation;
    private Long timestamp;

    public InventoryUpdateEvent() {
        this.timestamp = System.currentTimeMillis();
    }

    public InventoryUpdateEvent(String storeId, String itemId, Integer quantity, String operation) {
        this.storeId = storeId;
        this.itemId = itemId;
        this.quantity = quantity;
        this.operation = operation;
        this.timestamp = System.currentTimeMillis();
    }

    // Getters y Setters
    public String getStoreId() {
        return storeId;
    }

    public void setStoreId(String storeId) {
        this.storeId = storeId;
    }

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

    public Long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Long timestamp) {
        this.timestamp = timestamp;
    }

    @Override
    public String toString() {
        return "InventoryUpdateEvent{" +
                "storeId='" + storeId + '\'' +
                ", itemId='" + itemId + '\'' +
                ", quantity=" + quantity +
                ", operation='" + operation + '\'' +
                ", timestamp=" + timestamp +
                '}';
    }
}

