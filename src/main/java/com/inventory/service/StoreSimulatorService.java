package com.inventory.service;

import com.inventory.dto.InventoryUpdateEvent;
import com.inventory.dto.InventoryUpdateRequest;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Servicio que simula múltiples tiendas en un sistema distribuido.
 * <p>
 * Este componente simula el comportamiento de un sistema distribuido real donde:
 * - Múltiples tiendas envían actualizaciones periódicas al servidor central
 * - Las actualizaciones se procesan de forma asíncrona a través de una cola de eventos
 * - Cada tienda tiene comportamientos diferentes (más compras, más ventas, etc.)
 * - Se simula la concurrencia real que ocurriría en un entorno productivo
 * <p>
 * El simulador ayuda a probar el control de concurrencia optimista sin necesidad
 * de configurar un sistema distribuido real.
 */
@Service
public class StoreSimulatorService {

    private static final Logger logger = LoggerFactory.getLogger(StoreSimulatorService.class);

    private final InventoryService inventoryService;

    /**
     * Cola concurrente que simula un sistema de mensajería entre tiendas y servidor central.
     * En un sistema real, esto sería reemplazado por Apache Kafka, RabbitMQ, etc.
     */
    private final Queue<InventoryUpdateEvent> eventQueue = new ConcurrentLinkedQueue<>();

    /**
     * Configuración de las tiendas simuladas.
     * Cada tienda tiene características diferentes para simular variedad real.
     */
    private final List<SimulatedStore> stores = Arrays.asList(
            new SimulatedStore("STORE_ALPHA", "Store Alpha", OperationPreference.MOSTLY_IN, 0.7),
            new SimulatedStore("STORE_BETA", "Store Beta", OperationPreference.MOSTLY_OUT, 0.6),
            new SimulatedStore("STORE_GAMMA", "Store Gamma", OperationPreference.MIXED, 0.5)
    );

    /**
     * Items disponibles para las operaciones de las tiendas.
     */
    private final List<String> availableItems = Arrays.asList("ITEM001", "ITEM002", "ITEM003");

    /**
     * Control de si el simulador está activo.
     */
    private volatile boolean simulatorEnabled = true;

    @Autowired
    public StoreSimulatorService(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    /**
     * Inicializa el simulador después de la construcción del bean.
     */
    @PostConstruct
    public void initializeSimulator() {
        logger.info("STORE_SIMULATOR: Iniciando simulador de tiendas distribuidas");
        logger.info("STORE_SIMULATOR: Tiendas configuradas: {}",
                stores.stream().map(SimulatedStore::getName).toList());
        logger.info("STORE_SIMULATOR: Items disponibles: {}", availableItems);
    }

    /**
     * Genera eventos aleatorios de tiendas cada 5-10 segundos.
     * Simula el comportamiento irregular de tiendas reales.
     */
    @Scheduled(fixedDelay = 7000, initialDelay = 3000) // 7 segundos entre ejecuciones
    public void generateStoreEvents() {
        if (!simulatorEnabled) {
            return;
        }

        try {
            // Cada tienda tiene una probabilidad de generar un evento
            for (SimulatedStore store : stores) {
                if (ThreadLocalRandom.current().nextDouble() < store.getActivityWeight()) {
                    generateRandomEvent(store);
                }
            }

            logger.debug("STORE_SIMULATOR: Cola de eventos actual: {} pendientes", eventQueue.size());

        } catch (Exception e) {
            logger.error("STORE_SIMULATOR: Error generando eventos: {}", e.getMessage(), e);
        }
    }

    /**
     * Procesa eventos de la cola cada 2-3 segundos.
     * Simula el procesamiento asíncrono que ocurriría en un sistema real.
     */
    @Scheduled(fixedDelay = 2500, initialDelay = 5000)
    public void processEventQueue() {
        if (!simulatorEnabled) {
            return;
        }

        int processedCount = 0;
        int maxEventsPerBatch = 3; // Limita eventos por lote para simular procesamiento real

        while (processedCount < maxEventsPerBatch && !eventQueue.isEmpty()) {
            InventoryUpdateEvent event = eventQueue.poll();
            if (event != null) {
                processEvent(event);
                processedCount++;
            }
        }

        if (processedCount > 0) {
            logger.info("STORE_SIMULATOR: Procesados {} eventos de la cola", processedCount);
        }
    }

    /**
     * Genera un evento aleatorio para una tienda específica.
     */
    private void generateRandomEvent(SimulatedStore store) {
        try {
            String itemId = getRandomItem();
            String operation = determineOperation(store.getOperationPreference());
            Integer quantity = generateRandomQuantity(operation);

            InventoryUpdateEvent event = new InventoryUpdateEvent(
                    store.getId(), itemId, quantity, operation
            );

            eventQueue.offer(event);

            logger.info("STORE_SIMULATOR: {} generó evento - Item: {}, Cantidad: {}, Operación: {}",
                    store.getName(), itemId, quantity, operation);

        } catch (Exception e) {
            logger.warn("STORE_SIMULATOR: Error generando evento para {}: {}",
                    store.getName(), e.getMessage());
        }
    }

    /**
     * Procesa un evento individual de la cola.
     */
    private void processEvent(InventoryUpdateEvent event) {
        try {
            InventoryUpdateRequest request = new InventoryUpdateRequest(
                    event.getItemId(),
                    event.getQuantity(),
                    event.getOperation()
            );

            // Intenta procesar el evento
            inventoryService.updateInventory(request);

            logger.info("STORE_SIMULATOR: Evento procesado exitosamente - Store: {}, Item: {}, Op: {}",
                    event.getStoreId(), event.getItemId(), event.getOperation());

        } catch (Exception e) {
            logger.warn("STORE_SIMULATOR: Error procesando evento de {} para item {}: {}",
                    event.getStoreId(), event.getItemId(), e.getMessage());

            // En un sistema real, aquí se podría:
            // - Reencolar el evento para retry
            // - Enviar a una cola de dead letters
            // - Notificar a la tienda del error
        }
    }

    /**
     * Determina la operación basada en las preferencias de la tienda.
     */
    private String determineOperation(OperationPreference preference) {
        double random = ThreadLocalRandom.current().nextDouble();

        return switch (preference) {
            case MOSTLY_IN -> random < 0.8 ? "IN" : "OUT";      // 80% compras, 20% ventas
            case MOSTLY_OUT -> random < 0.7 ? "OUT" : "IN";     // 70% ventas, 30% compras
            case MIXED -> random < 0.5 ? "IN" : "OUT";          // 50% compras, 50% ventas
        };
    }

    /**
     * Genera una cantidad aleatoria apropiada para la operación.
     */
    private Integer generateRandomQuantity(String operation) {
        // Las compras tienden a ser en cantidades mayores que las ventas
        return "IN".equals(operation)
                ? ThreadLocalRandom.current().nextInt(1, 8)  // 1-7 unidades para compras
                : ThreadLocalRandom.current().nextInt(1, 4); // 1-3 unidades para ventas
    }

    /**
     * Selecciona un item aleatorio de la lista disponible.
     */
    private String getRandomItem() {
        return availableItems.get(ThreadLocalRandom.current().nextInt(availableItems.size()));
    }

    /**
     * Obtiene estadísticas del simulador.
     */
    public Map<String, Object> getSimulatorStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("enabled", simulatorEnabled);
        stats.put("queueSize", eventQueue.size());
        stats.put("storeCount", stores.size());
        stats.put("availableItems", availableItems.size());

        List<Map<String, Object>> storeStats = stores.stream()
                .map(store -> {
                    Map<String, Object> storeInfo = new HashMap<>();
                    storeInfo.put("id", store.getId());
                    storeInfo.put("name", store.getName());
                    storeInfo.put("preference", store.getOperationPreference());
                    storeInfo.put("activityWeight", store.getActivityWeight());
                    return storeInfo;
                })
                .toList();

        stats.put("stores", storeStats);
        return stats;
    }

    /**
     * Permite habilitar/deshabilitar el simulador dinámicamente.
     */
    public void setSimulatorEnabled(boolean enabled) {
        this.simulatorEnabled = enabled;
        logger.info("STORE_SIMULATOR: Simulador {}", enabled ? "HABILITADO" : "DESHABILITADO");
    }

    /**
     * Limpia la cola de eventos pendientes.
     */
    public void clearEventQueue() {
        int clearedEvents = eventQueue.size();
        eventQueue.clear();
        logger.info("STORE_SIMULATOR: Limpiados {} eventos de la cola", clearedEvents);
    }

    /**
     * Enum que define las preferencias de operación de cada tienda.
     */
    private enum OperationPreference {
        MOSTLY_IN,    // Tienda que principalmente hace compras (reabastecimiento)
        MOSTLY_OUT,   // Tienda que principalmente hace ventas
        MIXED         // Tienda con operaciones balanceadas
    }

    /**
     * Clase interna que representa una tienda simulada.
     */
    private static class SimulatedStore {
        private final String id;
        private final String name;
        private final OperationPreference operationPreference;
        private final double activityWeight; // Probabilidad de generar eventos

        public SimulatedStore(String id, String name, OperationPreference operationPreference, double activityWeight) {
            this.id = id;
            this.name = name;
            this.operationPreference = operationPreference;
            this.activityWeight = activityWeight;
        }

        public String getId() {
            return id;
        }

        public String getName() {
            return name;
        }

        public OperationPreference getOperationPreference() {
            return operationPreference;
        }

        public double getActivityWeight() {
            return activityWeight;
        }
    }
}