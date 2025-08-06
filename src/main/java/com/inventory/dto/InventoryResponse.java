package com.inventory.dto;

/**
 * DTO para respuestas de consultas de inventario.
 * <p>
 * Proporciona información completa del estado actual de un item,
 * incluyendo el número de versión para control de concurrencia.
 */
public class InventoryResponse {

    /**
     * Identificador único del item.
     */
    private String itemId;

    /**
     * Nombre descriptivo del producto.
     */
    private String name;

    /**
     * Stock actual del item.
     */
    private Integer currentStock;

    /**
     * Número de versión para control de concurrencia optimista.
     * Los clientes pueden usar este valor para detectar cambios
     * concurrentes antes de realizar actualizaciones.
     */
    private Long version;

    /**
     * Timestamp de la última actualización (formato ISO).
     */
    private String lastUpdated;

    // Constructores
    public InventoryResponse() {
    }

    public InventoryResponse(String itemId, String name, Integer currentStock, Long version) {
        this.itemId = itemId;
        this.name = name;
        this.currentStock = currentStock;
        this.version = version;
    }

    public InventoryResponse(String itemId, String name, Integer currentStock, Long version, String lastUpdated) {
        this.itemId = itemId;
        this.name = name;
        this.currentStock = currentStock;
        this.version = version;
        this.lastUpdated = lastUpdated;
    }

    // Getters y Setters
    public String getItemId() {
        return itemId;
    }

    public void setItemId(String itemId) {
        this.itemId = itemId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getCurrentStock() {
        return currentStock;
    }

    public void setCurrentStock(Integer currentStock) {
        this.currentStock = currentStock;
    }

    public Long getVersion() {
        return version;
    }

    public void setVersion(Long version) {
        this.version = version;
    }

    public String getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(String lastUpdated) {
        this.lastUpdated = lastUpdated;
    }

    @Override
    public String toString() {
        return "InventoryResponse{" +
                "itemId='" + itemId + '\'' +
                ", name='" + name + '\'' +
                ", currentStock=" + currentStock +
                ", version=" + version +
                ", lastUpdated='" + lastUpdated + '\'' +
                '}';
    }
}
