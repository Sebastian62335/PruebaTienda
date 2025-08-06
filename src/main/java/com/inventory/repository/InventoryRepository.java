package com.inventory.repository;

import com.inventory.entity.InventoryItem;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio para operaciones de acceso a datos de InventoryItem.
 * <p>
 * Utiliza Spring Data JPA para proporcionar operaciones CRUD básicas
 * y consultas personalizadas optimizadas para el control de concurrencia.
 * <p>
 * El control de concurrencia se maneja principalmente a través de
 * Optimistic Locking con el campo @Version en la entidad.
 */
@Repository
public interface InventoryRepository extends JpaRepository<InventoryItem, String> {

    /**
     * Busca un item por su ID con bloqueo optimista.
     * <p>
     * Esta consulta utiliza OPTIMISTIC_FORCE_INCREMENT para garantizar
     * que el campo version se incremente incluso si no hay cambios,
     * útil para detectar lecturas concurrentes.
     *
     * @param itemId ID del item a buscar
     * @return Optional con el item si existe, vacío si no
     */
    @Lock(LockModeType.OPTIMISTIC_FORCE_INCREMENT)
    @Query("SELECT i FROM InventoryItem i WHERE i.itemId = :itemId")
    Optional<InventoryItem> findByIdWithLock(@Param("itemId") String itemId);

    /**
     * Busca todos los items ordenados por nombre.
     *
     * @return Lista de todos los items ordenados alfabéticamente
     */
    @Query("SELECT i FROM InventoryItem i ORDER BY i.name ASC")
    List<InventoryItem> findAllOrderedByName();

    /**
     * Busca items con stock bajo un umbral específico.
     * Útil para alertas de reabastecimiento.
     *
     * @param threshold Umbral mínimo de stock
     * @return Lista de items con stock bajo
     */
    @Query("SELECT i FROM InventoryItem i WHERE i.currentStock < :threshold ORDER BY i.currentStock ASC")
    List<InventoryItem> findItemsWithLowStock(@Param("threshold") Integer threshold);

    /**
     * Busca items sin stock (stock = 0).
     *
     * @return Lista de items agotados
     */
    @Query("SELECT i FROM InventoryItem i WHERE i.currentStock = 0")
    List<InventoryItem> findOutOfStockItems();

    /**
     * Cuenta el total de items en inventario.
     *
     * @return Número total de items diferentes
     */
    @Query("SELECT COUNT(i) FROM InventoryItem i")
    Long countTotalItems();

    /**
     * Calcula el valor total del inventario (suma de todos los stocks).
     *
     * @return Suma total de unidades en inventario
     */
    @Query("SELECT COALESCE(SUM(i.currentStock), 0) FROM InventoryItem i")
    Long calculateTotalStock();

    /**
     * Busca items por nombre (búsqueda parcial, case-insensitive).
     *
     * @param name Nombre o parte del nombre a buscar
     * @return Lista de items que coinciden con la búsqueda
     */
    @Query("SELECT i FROM InventoryItem i WHERE LOWER(i.name) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<InventoryItem> findByNameContainingIgnoreCase(@Param("name") String name);

    /**
     * Verifica si existe un item con el ID especificado.
     *
     * @param itemId ID del item a verificar
     * @return true si existe, false en caso contrario
     */
    boolean existsByItemId(String itemId);

    /**
     * Busca items actualizados después de una fecha específica.
     * Útil para sincronización entre sistemas.
     *
     * @param timestamp Timestamp de referencia
     * @return Lista de items modificados después del timestamp
     */
    @Query("SELECT i FROM InventoryItem i WHERE i.lastUpdated > :timestamp ORDER BY i.lastUpdated DESC")
    List<InventoryItem> findItemsUpdatedAfter(@Param("timestamp") java.time.LocalDateTime timestamp);
}