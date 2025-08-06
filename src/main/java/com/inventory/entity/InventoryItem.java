package com.inventory.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Entidad que representa un item del inventario.
 * <p>
 * Esta clase implementa control de concurrencia optimista mediante
 * el campo 'version' que es gestionado automáticamente por JPA.
 * <p>
 * Cuando dos transacciones intentan modificar el mismo registro
 * simultáneamente, JPA detectará el conflicto y lanzará una
 * OptimisticLockException.
 */
@Entity
@Table(name = "inventory_items")
public class InventoryItem {

    /**
     * Identificador único del item.
     * Ejemplo: "ITEM001", "LAPTOP_GAMING_001"
     */
    @Id
    @Column(name = "item_id", nullable = false, unique = true)
    @NotBlank(message = "Item ID no puede estar vacío")
    private String itemId;

    /**
     * Nombre descriptivo del producto.
     * Ejemplo: "Laptop Gaming MSI", "Mouse Inalámbrico Logitech"
     */
    @Column(name = "name", nullable = false)
    @NotBlank(message = "El nombre del item no puede estar vacío")
    private String name;

    /**
     * Stock actual del item.
     * No puede ser negativo según las reglas de negocio.
     */
    @Column(name = "current_stock", nullable = false)
    @NotNull(message = "El stock actual no puede ser null")
    @Min(value = 0, message = "El stock no puede ser negativo")
    private Integer currentStock;

    /**
     * Campo de versión para control de concurrencia optimista.
     * <p>
     * Este campo es gestionado automáticamente por JPA:
     * - Se incrementa automáticamente en cada UPDATE
     * - Si dos transacciones leen la misma versión y ambas intentan
     * actualizar, solo la primera tendrá éxito
     * - La segunda lanzará OptimisticLockException
     */
    @Version
    @Column(name = "version")
    private Long version;

    /**
     * Timestamp de la última actualización.
     * Se actualiza automáticamente en cada modificación.
     */
    @Column(name = "last_updated")
    private LocalDateTime lastUpdated;

    /**
     * Constructor por defecto requerido por JPA.
     */
    public InventoryItem() {
    }

    /**
     * Constructor para crear un nuevo item de inventario.
     *
     * @param itemId       Identificador único del item
     * @param name         Nombre descriptivo del producto
     * @param currentStock Stock inicial (debe ser >= 0)
     */
    public InventoryItem(String itemId, String name, Integer currentStock) {
        this.itemId = itemId;
        this.name = name;
        this.currentStock = currentStock;
        this.lastUpdated = LocalDateTime.now();
    }

    /**
     * Actualiza el timestamp antes de cada operación de persistencia.
     */
    @PreUpdate
    @PrePersist
    public void updateTimestamp() {
        this.lastUpdated = LocalDateTime.now();
    }

    /**
     * Actualiza el stock del item validando que no sea negativo.
     *
     * @param newStock Nuevo valor de stock
     * @throws IllegalArgumentException si el stock es negativo
     */
    public void updateStock(Integer newStock) {
        if (newStock < 0) {
            throw new IllegalArgumentException(
                    String.format("Stock no puede ser negativo. Valor recibido: %d para item %s",
                            newStock, itemId)
            );
        }
        this.currentStock = newStock;
    }

    /**
     * Verifica si hay suficiente stock para una operación de salida.
     *
     * @param requestedQuantity Cantidad solicitada
     * @return true si hay suficiente stock, false en caso contrario
     */
    public boolean hasEnoughStock(Integer requestedQuantity) {
        return this.currentStock >= requestedQuantity;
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

    public LocalDateTime getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(LocalDateTime lastUpdated) {
        this.lastUpdated = lastUpdated;
    }

    // equals, hashCode y toString para mejor debugging

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        InventoryItem that = (InventoryItem) o;
        return Objects.equals(itemId, that.itemId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(itemId);
    }

    @Override
    public String toString() {
        return "InventoryItem{" +
                "itemId='" + itemId + '\'' +
                ", name='" + name + '\'' +
                ", currentStock=" + currentStock +
                ", version=" + version +
                ", lastUpdated=" + lastUpdated +
                '}';
    }
}