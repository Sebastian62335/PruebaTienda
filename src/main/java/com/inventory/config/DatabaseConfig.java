package com.inventory.config;

import com.inventory.entity.InventoryItem;
import com.inventory.repository.InventoryRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * Configuración de base de datos y carga de datos iniciales.
 * <p>
 * Esta clase se encarga de:
 * - Configurar la inicialización de la base de datos SQLite
 * - Cargar datos de prueba al iniciar la aplicación
 * - Configurar transacciones para el control de concurrencia
 */
@Configuration
@EnableTransactionManagement
public class DatabaseConfig {

    private static final Logger logger = LoggerFactory.getLogger(DatabaseConfig.class);

    /**
     * Bean que se ejecuta al iniciar la aplicación para cargar datos iniciales.
     * <p>
     * Crea 3 items de ejemplo con stock inicial que serán utilizados
     * por el simulador de tiendas y las pruebas de la API.
     */
    @Bean
    public CommandLineRunner initDatabase(@Autowired InventoryRepository repository) {
        return args -> {
            logger.info("DATABASE_INIT: Inicializando base de datos con datos de prueba");

            // Verificar si ya existen datos para evitar duplicados
            if (repository.count() > 0) {
                logger.info("DATABASE_INIT: Base de datos ya contiene datos, omitiendo inicialización");
                return;
            }

            // Crear items iniciales
            InventoryItem item1 = new InventoryItem("ITEM001", "Laptop Gaming MSI", 10);
            InventoryItem item2 = new InventoryItem("ITEM002", "Mouse Inalámbrico Logitech", 25);
            InventoryItem item3 = new InventoryItem("ITEM003", "Teclado Mecánico RGB", 15);

            // Guardar en base de datos
            repository.save(item1);
            repository.save(item2);
            repository.save(item3);

            logger.info("DATABASE_INIT: Datos iniciales cargados exitosamente:");
            logger.info("  - {} con stock {}", item1.getName(), item1.getCurrentStock());
            logger.info("  - {} con stock {}", item2.getName(), item2.getCurrentStock());
            logger.info("  - {} con stock {}", item3.getName(), item3.getCurrentStock());

            // Mostrar estadísticas iniciales
            long totalItems = repository.count();
            long totalStock = repository.calculateTotalStock();

            logger.info("DATABASE_INIT: Estadísticas iniciales - {} items, {} unidades totales",
                    totalItems, totalStock);
        };
    }
}