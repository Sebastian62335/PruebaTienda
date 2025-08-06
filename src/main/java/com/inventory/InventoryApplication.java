package com.inventory;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * Aplicación principal del Sistema de Gestión de Inventario Distribuido.
 * <p>
 * Esta aplicación simula un sistema distribuido donde múltiples tiendas
 * pueden actualizar el inventario de forma concurrente, implementando
 * control de concurrencia optimista para mantener la consistencia.
 * <p>
 * Características principales:
 * - API REST para gestión de inventario
 * - Control de concurrencia con versioning
 * - Simulación de múltiples tiendas
 * - Procesamiento asíncrono de eventos
 * - Persistencia con SQLite embebido
 *
 * @author Sistema de Inventario
 * @version 1.0.0
 */
@SpringBootApplication
@EnableScheduling  // Habilita tareas programadas para el simulador
@EnableTransactionManagement  // Habilita gestión declarativa de transacciones
public class InventoryApplication {

    /**
     * Método principal de la aplicación.
     *
     * @param args Argumentos de línea de comandos
     */
    public static void main(String[] args) {
        SpringApplication.run(InventoryApplication.class, args);

        // Log de inicio de aplicación
        System.out.println("\n" +
                "=====================================================\n" +
                "🏪 SISTEMA DE INVENTARIO DISTRIBUIDO INICIADO\n" +
                "=====================================================\n" +
                "📡 API disponible en: http://localhost:8080\n" +
                "🔍 Endpoints principales:\n" +
                "   - GET  /inventory          → Listar inventario\n" +
                "   - GET  /inventory/{itemId} → Consultar item\n" +
                "   - POST /inventory/update   → Actualizar stock\n" +
                "\n" +
                "🏪 Simulador de tiendas: ACTIVO\n" +
                "🔒 Control de concurrencia: OPTIMISTIC LOCKING\n" +
                "💾 Base de datos: SQLite (inventory.db)\n" +
                "=====================================================\n"
        );
    }
}