-- Script de inicialización de datos para SQLite
-- Este archivo se ejecuta automáticamente al iniciar la aplicación
-- si no existen datos previos (manejado por DatabaseConfig.java)

-- Nota: La creación de tablas es manejada automáticamente por Hibernate
-- basándose en las anotaciones JPA de las entidades

-- Los datos iniciales son insertados por DatabaseConfig.java para tener
-- mejor control programático y logging

-- Este archivo se mantiene como referencia de la estructura de datos esperada

/*
-- Ejemplo de datos que serían insertados:

INSERT INTO inventory_items (item_id, name, current_stock, version, last_updated)
VALUES
    ('ITEM001', 'Laptop Gaming MSI', 10, 0, datetime('now')),
    ('ITEM002', 'Mouse Inalámbrico Logitech', 25, 0, datetime('now')),
    ('ITEM003', 'Teclado Mecánico RGB', 15, 0, datetime('now'));
*/