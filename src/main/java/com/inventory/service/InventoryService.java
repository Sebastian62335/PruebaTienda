package com.inventory.service;

import com.inventory.dto.InventoryResponse;
import com.inventory.dto.InventoryUpdateRequest;
import com.inventory.entity.InventoryItem;
import com.inventory.exception.ConcurrencyException;
import com.inventory.exception.InsufficientStockException;
import com.inventory.exception.InvalidOperationException;
import com.inventory.exception.ItemNotFoundException;
import com.inventory.repository.InventoryRepository;
import jakarta.persistence.OptimisticLockException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Servicio principal para la gestión de inventario.
 * <p>
 * Implementa la lógica de negocio para las operaciones de inventario
 * incluyendo control de concurrencia optimista y validaciones de negocio.
 * <p>
 * Características principales:
 * - Control de concurrencia con manejo de OptimisticLockException
 * - Validación de stock suficiente para operaciones OUT
 * - Logging detallado para auditoría y debugging
 * - Transacciones para garantizar consistencia
 */
@Service
@Transactional
public class InventoryService {

    private static final Logger logger = LoggerFactory.getLogger(InventoryService.class);
    private static final DateTimeFormatter DATETIME_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    private final InventoryRepository inventoryRepository;

    @Autowired
    public InventoryService(InventoryRepository inventoryRepository) {
        this.inventoryRepository = inventoryRepository;
    }

    /**
     * Actualiza el inventario de un item específico.
     * <p>
     * Esta operación implementa control de concurrencia optimista:
     * - Lee el item actual con su versión
     * - Calcula el nuevo stock según la operación (IN/OUT)
     * - Valida que el stock no sea negativo
     * - Guarda con incremento automático de versión
     * - Si hay conflicto de concurrencia, lanza ConcurrencyException
     *
     * @param request Solicitud de actualización con itemId, quantity y operation
     * @return InventoryResponse con el estado actualizado del item
     * @throws ItemNotFoundException      si el item no existe
     * @throws InsufficientStockException si no hay stock suficiente para operación OUT
     * @throws ConcurrencyException       si hay conflicto de concurrencia
     */
    public InventoryResponse updateInventory(InventoryUpdateRequest request) {
        logger.info("INVENTORY_UPDATE: Iniciando actualización - Item: {}, Cantidad: {}, Operación: {}",
                request.getItemId(), request.getQuantity(), request.getOperation());

        try {
            // Buscar el item actual
            InventoryItem item = inventoryRepository.findById(request.getItemId())
                    .orElseThrow(() -> new ItemNotFoundException(request.getItemId()));

            Long versionAnterior = item.getVersion();
            Integer stockAnterior = item.getCurrentStock();

            // Calcular nuevo stock según la operación
            Integer newStock = calculateNewStock(item.getCurrentStock(),
                    request.getQuantity(),
                    request.getOperation());

            // Validar stock suficiente para operaciones OUT
            if ("OUT".equals(request.getOperation()) && !item.hasEnoughStock(request.getQuantity())) {
                throw new InsufficientStockException(request.getItemId(),
                        request.getQuantity(),
                        item.getCurrentStock());
            }

            // Actualizar stock
            item.updateStock(newStock);

            // Guardar cambios (JPA incrementará automáticamente la versión)
            InventoryItem updatedItem = inventoryRepository.save(item);

            logger.info("INVENTORY_UPDATE: Actualización exitosa - Item: {}, Stock: {} → {}, Versión: {} → {}",
                    request.getItemId(), stockAnterior, newStock, versionAnterior, updatedItem.getVersion());

            return convertToResponse(updatedItem);

        } catch (OptimisticLockException e) {
            logger.warn("CONCURRENCY_CONFLICT: Conflicto detectado para item {} - {}",
                    request.getItemId(), e.getMessage());
            throw new ConcurrencyException(request.getItemId(),
                    "El item fue modificado por otra transacción durante la actualización");
        } catch (Exception e) {
            logger.error("INVENTORY_UPDATE_ERROR: Error inesperado actualizando item {}: {}",
                    request.getItemId(), e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Consulta un item específico del inventario.
     *
     * @param itemId ID del item a consultar
     * @return InventoryResponse con la información del item
     * @throws ItemNotFoundException si el item no existe
     */
    @Transactional(readOnly = true)
    public InventoryResponse getInventoryItem(String itemId) {
        logger.debug("INVENTORY_QUERY: Consultando item {}", itemId);

        InventoryItem item = inventoryRepository.findById(itemId)
                .orElseThrow(() -> new ItemNotFoundException(itemId));

        return convertToResponse(item);
    }

    /**
     * Obtiene todo el inventario ordenado por nombre.
     *
     * @return Lista de InventoryResponse con todos los items
     */
    @Transactional(readOnly = true)
    public List<InventoryResponse> getAllInventory() {
        logger.debug("INVENTORY_QUERY: Consultando inventario completo");

        List<InventoryItem> items = inventoryRepository.findAllOrderedByName();

        return items.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Obtiene estadísticas del inventario.
     *
     * @return Map con estadísticas generales del inventario
     */
    @Transactional(readOnly = true)
    public java.util.Map<String, Object> getInventoryStats() {
        logger.debug("INVENTORY_STATS: Calculando estadísticas");

        java.util.Map<String, Object> stats = new java.util.HashMap<>();
        stats.put("totalItems", inventoryRepository.countTotalItems());
        stats.put("totalStock", inventoryRepository.calculateTotalStock());
        stats.put("outOfStockItems", inventoryRepository.findOutOfStockItems().size());
        stats.put("lowStockItems", inventoryRepository.findItemsWithLowStock(5).size());

        return stats;
    }

    /**
     * Busca items con stock bajo un umbral específico.
     *
     * @param threshold Umbral mínimo de stock
     * @return Lista de items con stock bajo
     */
    @Transactional(readOnly = true)
    public List<InventoryResponse> getLowStockItems(Integer threshold) {
        logger.debug("INVENTORY_QUERY: Consultando items con stock < {}", threshold);

        List<InventoryItem> items = inventoryRepository.findItemsWithLowStock(threshold);

        return items.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Calcula el nuevo stock basado en la operación solicitada.
     *
     * @param currentStock Stock actual
     * @param quantity     Cantidad de la operación
     * @param operation    Tipo de operación ("IN" o "OUT")
     * @return Nuevo stock calculado
     */
    private Integer calculateNewStock(Integer currentStock, Integer quantity, String operation) {
        return switch (operation.toUpperCase()) {
            case "IN" -> currentStock + quantity;  // Entrada: suma stock
            case "OUT" -> currentStock - quantity; // Salida: resta stock
            default -> throw new InvalidOperationException(operation,
                    "Operación debe ser 'IN' para entrada o 'OUT' para salida");
        };
    }

    /**
     * Convierte una entidad InventoryItem a InventoryResponse.
     *
     * @param item Entidad a convertir
     * @return DTO de respuesta
     */
    private InventoryResponse convertToResponse(InventoryItem item) {
        String lastUpdated = item.getLastUpdated() != null
                ? item.getLastUpdated().format(DATETIME_FORMATTER)
                : null;

        return new InventoryResponse(
                item.getItemId(),
                item.getName(),
                item.getCurrentStock(),
                item.getVersion(),
                lastUpdated
        );
    }

    /**
     * Método de utilidad para testing - permite obtener versión actual de un item.
     *
     * @param itemId ID del item
     * @return Versión actual del item
     */
    public Long getCurrentVersion(String itemId) {
        return inventoryRepository.findById(itemId)
                .map(InventoryItem::getVersion)
                .orElse(null);
    }

    /**
     * Método de utilidad para obtener stock actual sin crear respuesta completa.
     *
     * @param itemId ID del item
     * @return Stock actual del item
     */
    public Integer getCurrentStock(String itemId) {
        return inventoryRepository.findById(itemId)
                .map(InventoryItem::getCurrentStock)
                .orElse(null);
    }
}