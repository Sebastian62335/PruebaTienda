package com.inventory.controller;

import com.inventory.dto.InventoryResponse;
import com.inventory.dto.InventoryUpdateRequest;
import com.inventory.service.InventoryService;
import com.inventory.service.StoreSimulatorService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Controlador REST para la gestión de inventario.
 * <p>
 * Proporciona endpoints para:
 * - Consultar inventario completo o items específicos
 * - Actualizar stock mediante operaciones IN/OUT
 * - Obtener estadísticas del sistema
 * - Controlar el simulador de tiendas
 * <p>
 * Todos los endpoints manejan errores de forma consistente a través
 * del GlobalExceptionHandler y retornan códigos HTTP apropiados.
 */
@RestController
@RequestMapping("/inventory")
@Validated
@CrossOrigin(origins = "*") // Para permitir pruebas desde diferentes clientes
public class InventoryController {

    private static final Logger logger = LoggerFactory.getLogger(InventoryController.class);

    private final InventoryService inventoryService;
    private final StoreSimulatorService storeSimulatorService;

    @Autowired
    public InventoryController(InventoryService inventoryService,
                               StoreSimulatorService storeSimulatorService) {
        this.inventoryService = inventoryService;
        this.storeSimulatorService = storeSimulatorService;
    }

    /**
     * Actualiza el inventario de un item específico.
     * <p>
     * POST /inventory/update
     * <p>
     * Body ejemplo:
     * {
     * "itemId": "ITEM001",
     * "quantity": 5,
     * "operation": "IN"
     * }
     *
     * @param request Datos de la actualización
     * @return ResponseEntity con el estado actualizado del item
     */
    @PostMapping("/update")
    public ResponseEntity<InventoryResponse> updateInventory(
            @Valid @RequestBody InventoryUpdateRequest request) {

        logger.info("API_REQUEST: POST /inventory/update - Item: {}, Quantity: {}, Operation: {}",
                request.getItemId(), request.getQuantity(), request.getOperation());

        InventoryResponse response = inventoryService.updateInventory(request);

        logger.info("API_RESPONSE: Actualización exitosa - Item: {}, Stock: {}, Version: {}",
                response.getItemId(), response.getCurrentStock(), response.getVersion());

        return ResponseEntity.ok(response);
    }

    /**
     * Consulta un item específico del inventario.
     * <p>
     * GET /inventory/{itemId}
     *
     * @param itemId ID del item a consultar
     * @return ResponseEntity con la información del item
     */
    @GetMapping("/{itemId}")
    public ResponseEntity<InventoryResponse> getInventoryItem(
            @PathVariable @NotBlank String itemId) {

        logger.info("API_REQUEST: GET /inventory/{}", itemId);

        InventoryResponse response = inventoryService.getInventoryItem(itemId);

        logger.debug("API_RESPONSE: Item consultado - {}", response.getItemId());

        return ResponseEntity.ok(response);
    }

    /**
     * Obtiene todo el inventario.
     * <p>
     * GET /inventory
     *
     * @return ResponseEntity con la lista completa de items
     */
    @GetMapping
    public ResponseEntity<List<InventoryResponse>> getAllInventory() {

        logger.info("API_REQUEST: GET /inventory - Listado completo");

        List<InventoryResponse> inventory = inventoryService.getAllInventory();

        logger.info("API_RESPONSE: Inventario completo - {} items encontrados", inventory.size());

        return ResponseEntity.ok(inventory);
    }

    /**
     * Obtiene estadísticas generales del inventario.
     * <p>
     * GET /inventory/stats
     *
     * @return ResponseEntity con estadísticas del sistema
     */
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getInventoryStats() {

        logger.info("API_REQUEST: GET /inventory/stats");

        Map<String, Object> stats = inventoryService.getInventoryStats();

        logger.debug("API_RESPONSE: Estadísticas calculadas");

        return ResponseEntity.ok(stats);
    }

    /**
     * Obtiene items con stock bajo un umbral específico.
     * <p>
     * GET /inventory/low-stock?threshold=5
     *
     * @param threshold Umbral mínimo de stock (por defecto 5)
     * @return ResponseEntity con items de stock bajo
     */
    @GetMapping("/low-stock")
    public ResponseEntity<List<InventoryResponse>> getLowStockItems(
            @RequestParam(defaultValue = "5") Integer threshold) {

        logger.info("API_REQUEST: GET /inventory/low-stock?threshold={}", threshold);

        List<InventoryResponse> lowStockItems = inventoryService.getLowStockItems(threshold);

        logger.info("API_RESPONSE: {} items con stock < {}", lowStockItems.size(), threshold);

        return ResponseEntity.ok(lowStockItems);
    }

    // ========== ENDPOINTS DEL SIMULADOR ==========

    /**
     * Obtiene estadísticas del simulador de tiendas.
     * <p>
     * GET /inventory/simulator/stats
     *
     * @return ResponseEntity con estadísticas del simulador
     */
    @GetMapping("/simulator/stats")
    public ResponseEntity<Map<String, Object>> getSimulatorStats() {

        logger.info("API_REQUEST: GET /inventory/simulator/stats");

        Map<String, Object> stats = storeSimulatorService.getSimulatorStats();

        return ResponseEntity.ok(stats);
    }

    /**
     * Habilita o deshabilita el simulador de tiendas.
     * <p>
     * POST /inventory/simulator/toggle?enabled=true
     *
     * @param enabled true para habilitar, false para deshabilitar
     * @return ResponseEntity con el nuevo estado
     */
    @PostMapping("/simulator/toggle")
    public ResponseEntity<Map<String, Object>> toggleSimulator(
            @RequestParam boolean enabled) {

        logger.info("API_REQUEST: POST /inventory/simulator/toggle?enabled={}", enabled);

        storeSimulatorService.setSimulatorEnabled(enabled);

        Map<String, Object> response = Map.of(
                "message", "Simulador " + (enabled ? "habilitado" : "deshabilitado"),
                "enabled", enabled
        );

        return ResponseEntity.ok(response);
    }

    /**
     * Limpia la cola de eventos pendientes del simulador.
     * <p>
     * POST /inventory/simulator/clear-queue
     *
     * @return ResponseEntity con confirmación
     */
    @PostMapping("/simulator/clear-queue")
    public ResponseEntity<Map<String, Object>> clearSimulatorQueue() {

        logger.info("API_REQUEST: POST /inventory/simulator/clear-queue");

        storeSimulatorService.clearEventQueue();

        Map<String, Object> response = Map.of(
                "message", "Cola de eventos limpiada exitosamente"
        );

        return ResponseEntity.ok(response);
    }

    // ========== ENDPOINT DE SALUD ==========

    /**
     * Endpoint de health check para monitoreo.
     * <p>
     * GET /inventory/health
     *
     * @return ResponseEntity indicando que el servicio está activo
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> healthCheck() {

        Map<String, Object> health = Map.of(
                "status", "UP",
                "service", "Inventory Management System",
                "timestamp", System.currentTimeMillis(),
                "version", "1.0.0"
        );

        return ResponseEntity.ok(health);
    }

    // ========== MANEJO DE ERRORES ESPECÍFICOS DEL CONTROLADOR ==========

    /**
     * Maneja errores de validación de parámetros de path.
     */
    @ExceptionHandler(jakarta.validation.ConstraintViolationException.class)
    public ResponseEntity<Map<String, Object>> handlePathValidationError(
            jakarta.validation.ConstraintViolationException ex) {

        logger.warn("API_ERROR: Error de validación en parámetros: {}", ex.getMessage());

        Map<String, Object> error = Map.of(
                "timestamp", System.currentTimeMillis(),
                "status", HttpStatus.BAD_REQUEST.value(),
                "error", "Parámetros inválidos",
                "message", ex.getMessage()
        );

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }
}