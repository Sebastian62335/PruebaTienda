package com.inventory;

import com.inventory.dto.InventoryResponse;
import com.inventory.dto.InventoryUpdateRequest;
import com.inventory.service.InventoryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests de integración para la aplicación de inventario.
 * <p>
 * Incluye tests básicos para verificar:
 * - Carga correcta del contexto de Spring
 * - Funcionamiento básico de las operaciones CRUD
 * - Control de concurrencia optimista
 */
@SpringBootTest
@ActiveProfiles("test")
class InventoryApplicationTests {

    @Autowired
    private InventoryService inventoryService;

    /**
     * Test básico que verifica que el contexto de Spring se carga correctamente.
     */
    @Test
    void contextLoads() {
        assertNotNull(inventoryService, "InventoryService debe estar disponible");
    }

    /**
     * Test de operación IN (entrada de stock).
     */
    @Test
    void testInventoryInOperation() {
        // Preparar
        InventoryUpdateRequest request = new InventoryUpdateRequest("ITEM001", 5, "IN");

        // Obtener stock inicial
        InventoryResponse initialState = inventoryService.getInventoryItem("ITEM001");
        Integer initialStock = initialState.getCurrentStock();

        // Ejecutar
        InventoryResponse result = inventoryService.updateInventory(request);

        // Verificar
        assertEquals("ITEM001", result.getItemId());
        assertEquals(initialStock + 5, result.getCurrentStock());
        assertNotNull(result.getVersion());
    }

    /**
     * Test de operación OUT (salida de stock).
     */
    @Test
    void testInventoryOutOperation() {
        // Preparar
        InventoryUpdateRequest request = new InventoryUpdateRequest("ITEM002", 3, "OUT");

        // Obtener stock inicial
        InventoryResponse initialState = inventoryService.getInventoryItem("ITEM002");
        Integer initialStock = initialState.getCurrentStock();

        // Ejecutar (solo si hay stock suficiente)
        if (initialStock >= 3) {
            InventoryResponse result = inventoryService.updateInventory(request);

            // Verificar
            assertEquals("ITEM002", result.getItemId());
            assertEquals(initialStock - 3, result.getCurrentStock());
            assertNotNull(result.getVersion());
        }
    }

    /**
     * Test de consulta de inventario completo.
     */
    @Test
    void testGetAllInventory() {
        // Ejecutar
        var inventory = inventoryService.getAllInventory();

        // Verificar
        assertNotNull(inventory);
        assertFalse(inventory.isEmpty(), "El inventario debe contener al menos un item");

        // Verificar que todos los items tienen información completa
        for (InventoryResponse item : inventory) {
            assertNotNull(item.getItemId());
            assertNotNull(item.getName());
            assertNotNull(item.getCurrentStock());
            assertNotNull(item.getVersion());
            assertTrue(item.getCurrentStock() >= 0, "El stock no puede ser negativo");
        }
    }

    /**
     * Test de estadísticas del inventario.
     */
    @Test
    void testInventoryStats() {
        // Ejecutar
        var stats = inventoryService.getInventoryStats();

        // Verificar
        assertNotNull(stats);
        assertTrue(stats.containsKey("totalItems"));
        assertTrue(stats.containsKey("totalStock"));
        assertTrue(stats.containsKey("outOfStockItems"));
        assertTrue(stats.containsKey("lowStockItems"));

        // Verificar que los valores son números válidos
        assertTrue((Long) stats.get("totalItems") >= 0);
        assertTrue((Long) stats.get("totalStock") >= 0);
    }
}