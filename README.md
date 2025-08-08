Sistema Distribuido de Gestión de Inventario
Decisiones Técnicas
Base de Datos: SQLite
Embebida, sin configuración externa necesaria con el fin de no requerir configuraciones en nuevos hardware donde se ejecutará localmente, debido a que es fácil de distribuir y ejecutar.
Propuesta de arquitectura
Para abordar los retos de consistencia y latencia en un escenario distribuido, propongo una arquitectura basada en microservicios desacoplados, donde cada tienda (o punto de venta) interactúa con un servicio de inventario centralizado expuesto vía API REST. Para evitar un cuello de botella y mejorar la disponibilidad, el servicio de inventario podría escalar horizontalmente detrás de un balanceador de carga.
Para la consistencia, planteo el uso de control de concurrencia optimista (Optimistic Locking) en la capa de persistencia, que permite manejar múltiples actualizaciones concurrentes minimizando bloqueos y manteniendo el rendimiento. Además, la introducción de un sistema de mensajería asincrónica (Kafka o RabbitMQ) permitiría procesar operaciones de inventario de forma eventual, ayudando a reducir la latencia percibida por los usuarios mientras el sistema mantiene integridad de datos.
Finalmente, para escenarios de alta demanda o alta latencia geográfica, se puede complementar con caché distribuida (por ejemplo Redis) para lecturas rápidas.
Manejo de llaves 

El núcleo de la API incluye los siguientes endpoints REST, diseñados para ser claros, intuitivos y fáciles de consumir:
* POST /inventory/update
Permite registrar entradas y salidas de stock, aceptando un cuerpo con los campos: itemId, quantity, operationType (IN/OUT) y storeId.
* GET /inventory/{itemId}
Devuelve el stock actual de un ítem específico, con detalles por tienda.
* GET /inventory/
Devuelve el stock actual de toda la tienda.
* GET /inventory/stats
Entrega estadísticas agregadas como cantidad total por ítem, movimientos recientes y tendencias
* POST /inventory/update
Body JSON ejemplo:

{
  "itemId": "ITEM001",
  "quantity": 5,
  "operation": "IN"
}
Descripción: Incrementa o decrementa el stock de un ítem. "operation" puede ser "IN" (entrada) o "OUT" (salida).
Estos endpoints están estructurados para seguir convenciones RESTful, lo que mejora la mantenibilidad y facilita la integración con sistemas externos o clientes móviles.

Justificacion de arquitectura y diseño 

Elegí una arquitectura basada en microservicios y API REST porque facilita el escalado horizontal, la resiliencia ante fallos parciales y la independencia del ciclo de desarrollo entre el frontend y backend. La separación de responsabilidades permite que el servicio de inventario evolucione de manera aislada, mientras otros microservicios (por ejemplo, facturación o usuarios) puedan comunicarse a través de la API.
El control de concurrencia optimista es clave en un entorno distribuido con múltiples tiendas actualizando inventario simultáneamente: evita bloqueos prolongados y reduce el riesgo de deadlocks que afectarían la latencia. Asimismo, exponer endpoints claros como /inventory/update o /inventory/stats simplifica la integración con otros sistemas o microservicios y brinda un diseño centrado en el dominio del negocio.
La decisión de agregar endpoints de simulación (/simulator/toggle) es estratégica: permite probar en entornos controlados la robustez de la solución ante condiciones de alta concurrencia, un aspecto esencial en sistemas distribuidos junto con los endpoints de (/clear-queue) que nos permite controlar aun mas el sistema.
Finalmente, la preparación para integrar mensajería asincrónica y caché distribuida en el futuro asegura que la arquitectura podrá crecer para manejar mayores cargas sin comprometer consistencia ni latencia, lo que la hace adecuada para entornos productivos de alta demanda.

Componentes Principales:

* REST API: Endpoints para gestión de inventario
* Inventory Service: Lógica de negocio con control de concurrencia
* Store Simulator: Simula múltiples tiendas enviando actualizaciones
* Event Queue: Cola de eventos para procesamiento asíncrono
* SQLite Database: Persistencia embebida con Spring Data JPA
Estructura del Proyecto
inventory-management/
--- src/
-   --- main/
-   -   --- java/
-   -   -   --- com/
-   -   -       --- inventory/
-   -   -           --- InventoryApplication.java
-   -   -           --- config/
-   -   -           -   --- DatabaseConfig.java
-   -   -           --- controller/
-   -   -           -   --- InventoryController.java
-   -   -           --- dto/
-   -   -           -   --- InventoryUpdateRequest.java
-   -   -           -   --- InventoryResponse.java
-   -   -           --- entity/
-   -   -           -   --- InventoryItem.java
-   -   -           --- repository/
-   -   -           -   --- InventoryRepository.java
-   -   -           --- service/
-   -   -           -   --- InventoryService.java
-   -   -           -   --- StoreSimulatorService.java
-   -   -           --- exception/
-   -   -               --- GlobalExceptionHandler.java
-   -   -               --- ConcurrencyException.java
-   -   -               --- ItemNotFoundException.java
-   -   --- resources/
-   -       --- application.yml
-   -       --- data.sql
-   --- test/
-       --- java/
-           --- com/
-               --- inventory/
-                   --- InventoryApplicationTests.java
--- pom.xml
--- README.md


Instrucciones de Ejecución
Requisitos Previos
* Java 17 o superior
* Maven 3.6+
Pasos para ejecutar:
1. Clonar y navegar al proyecto
git clone <https://github.com/Sebastian62335/PruebaTienda >
cd inventory-management
2. Compilar el proyecto
mvn clean compile
3. Ejecutar tests
mvn test
4. Ejecutar la aplicación
mvn spring-boot:run
La aplicación estará disponible en: http://localhost:8080
API Endpoints
1. Actualizar Inventario
POST /inventory/update
Request Body:
{
    "itemId": "ITEM001",
    "quantity": 5,
    "operation": "IN"
}
Response (200):
{
    "itemId": "ITEM001",
    "name": "Laptop Gaming",
    "currentStock": 15,
    "version": 2
}
Posibles respuestas de error:
* 400 Bad Request: Parámetros inválidos
* 404 Not Found: Item no encontrado
* 409 Conflict: Error de concurrencia 
2. Consultar Item Específico
GET /inventory/{itemId}
Response (200):
{
    "itemId": "ITEM001",
    "name": "Laptop Gaming",
    "currentStock": 10,
    "version": 1
}
3. Listar Todo el Inventario
GET /inventory
Response (200):
[
    {
        "itemId": "ITEM001",
        "name": "Laptop Gaming",
        "currentStock": 10,
        "version": 1
    },
    {
        "itemId": "ITEM002",
        "name": "Mouse Inalámbrico",
        "currentStock": 25,
        "version": 1
    }
]
 Simulación de Tiendas Distribuidas
El sistema incluye un simulador que representa 3 tiendas enviando actualizaciones cada 5-10 segundos:
* Store Alpha: Realiza principalmente compras (operaciones IN)
* Store Beta: Realiza principalmente ventas (operaciones OUT)
* Store Gamma: Realiza operaciones mixtas
Las actualizaciones se procesan a través de una cola de eventos concurrente que simula un sistema distribuido real.
Control de Concurrencia
Optimistic Locking
* Cada item tiene un campo version que se incrementa en cada actualización
* Si dos operaciones intentan modificar el mismo item simultáneamente, una fallará con error 409
* La aplicación cliente debe manejar estos errores y reintentar si es necesario
Ejemplo de Concurrencia:
Escenario: Dos tiendas intentan vender la última unidad

Store A: GET /inventory/ITEM001 - {stock: 1, version: 5}
Store B: GET /inventory/ITEM001 - {stock: 1, version: 5}

Store A: POST /inventory/update {itemId: "ITEM001", quantity: 1, operation: "OUT"}
         - SUCCESS (stock: 0, version: 6)

Store B: POST /inventory/update {itemId: "ITEM001", quantity: 1, operation: "OUT"}  
         - 409 CONFLICT - Version desactualizada

Resultado: Solo Store A logra vender, Store B debe consultar el estado actual
Ejemplos de Pruebas Concurrentes
Prueba 1: Múltiples Actualizaciones Simultáneas
# Terminal 1
curl -X POST http://localhost:8080/inventory/update \
  -H "Content-Type: application/json" \
  -d '{"itemId": "ITEM001", "quantity": 3, "operation": "OUT"}'

# Terminal 2 (ejecutar simultáneamente)
curl -X POST http://localhost:8080/inventory/update \
  -H "Content-Type: application/json" \
  -d '{"itemId": "ITEM001", "quantity": 2, "operation": "OUT"}'
Resultado Esperado: Una operación exitosa (200), otra con conflicto (409)
Prueba 2: Monitoreo de Simulación
# Observar cambios automáticos cada pocos segundos
watch -n 1 'curl -s http://localhost:8080/inventory'
Resultado Esperado: Stock cambiando automáticamente por las tiendas simuladas
Logs y Monitoreo
La aplicación registra:
* Todas las operaciones de inventario con timestamps
* Conflictos de concurrencia detectados
* Actividad del simulador de tiendas
* Procesamiento de eventos de la cola
Para ver logs en tiempo real:
mvn spring-boot:run | grep -E "(INVENTORY|STORE|CONCURRENCY)"
 Configuración
El archivo application.yml permite ajustar:
* Intervalo de simulación de tiendas
* Tamaño de la cola de eventos
* Configuración de base de datos
* Nivel de logging
Próximos Pasos / Mejoras
Para un entorno de producción, considerar:
* Migrar a PostgreSQL/MySQL
* Implementar Redis para caché distribuido
* Usar Apache Kafka para eventos reales
* Añadir métricas con Micrometer/Prometheus
* Implementar circuit breakers
* Añadir autenticación/autorización


 Sistema Distribuido de Gestión de Inventario - PROYECTO COMPLETO
 Características Implementadas
 Arquitectura Completa
* Spring Boot 3.x con Java 17
* SQLite embebido con Spring Data JPA
* Control de concurrencia optimista con @Version
* API REST con validaciones completas
* Simulador de tiendas distribuidas
Control de Concurrencia
* Optimistic Locking con JPA @Version
* Manejo de OptimisticLockException
* Respuestas HTTP 409 Conflict para conflictos
* Logging detallado de operaciones concurrentes
Simulación Distribuida
* 3 tiendas simuladas con comportamientos diferentes: 
o Store Alpha: Principalmente compras (80% IN, 20% OUT)
o Store Beta: Principalmente ventas (70% OUT, 30% IN)
o Store Gamma: Operaciones mixtas (50% cada una)
* Cola de eventos concurrente (ConcurrentLinkedQueue)
* Procesamiento asíncrono con @Scheduled
API REST Completa
* POST /inventory/update - Actualizar inventario
* GET /inventory/{itemId} - Consultar item específico
* GET /inventory - Listar todo el inventario
* GET /inventory/stats - Estadísticas del sistema
* GET /inventory/low-stock - Items con stock bajo
* GET /inventory/simulator/stats - Estado del simulador
* POST /inventory/simulator/toggle - Habilitar/deshabilitar simulador
* GET /inventory/health - Health check
 Persistencia y Datos
* SQLite embebido (archivo inventory.db)
* 3 items iniciales cargados automáticamente
* Hibernate con dialect SQLite
* Control de versiones automático
Manejo de Errores
* GlobalExceptionHandler centralizado
* Respuestas HTTP específicas por tipo de error
* Logging estructurado para auditoría
* Validaciones de entrada con Bean Validation

Prueba de API
Consultar inventario completo:
bash
curl http://localhost:8080/inventory
Consultar item específico:
bash
curl http://localhost:8080/inventory/ITEM001
Actualizar inventario (entrada):
bash
curl -X POST http://localhost:8080/inventory/update \
  -H "Content-Type: application/json" \
  -d '{"itemId": "ITEM001", "quantity": 5, "operation": "IN"}'
Actualizar inventario (salida):
bash
curl -X POST http://localhost:8080/inventory/update \
  -H "Content-Type: application/json" \
  -d '{"itemId": "ITEM001", "quantity": 2, "operation": "OUT"}'
Ver estadísticas:
bash
curl http://localhost:8080/inventory/stats
Ver estado del simulador:
bash
curl http://localhost:8080/inventory/simulator/stats
Pruebas de Concurrencia
Prueba 1: Conflicto de Concurrencia
bash
# Terminal 1
curl -X POST http://localhost:8080/inventory/update \
  -H "Content-Type: application/json" \
  -d '{"itemId": "ITEM001", "quantity": 3, "operation": "OUT"}'

# Terminal 2 (ejecutar simultáneamente)
curl -X POST http://localhost:8080/inventory/update \
  -H "Content-Type: application/json" \
  -d '{"itemId": "ITEM001", "quantity": 2, "operation": "OUT"}'
Resultado esperado: Una operación exitosa (200), otra con conflicto (409)
Prueba 2: Stock Insuficiente
bash
curl -X POST http://localhost:8080/inventory/update \
  -H "Content-Type: application/json" \
  -d '{"itemId": "ITEM001", "quantity": 999, "operation": "OUT"}'
Resultado esperado: Error 400 Bad Request con mensaje de stock insuficiente
Prueba 3: Monitoreo en Tiempo Real
bash
# Ver cambios automáticos cada segundo
watch -n 1 'curl -s http://localhost:8080/inventory | jq'
Características Técnicas Destacadas
Control de Concurrencia Optimista
* Campo version en entidad InventoryItem
* Incremento automático con cada UPDATE
* Detección de conflictos con OptimisticLockException
* Respuestas HTTP 409 con información detallada
Simulador Distribuido
* Eventos cada 5-10 segundos por tienda
* Procesamiento asíncrono cada 2-3 segundos
* Cola concurrente thread-safe
* Logging detallado de todas las operaciones
Arquitectura Limpia
* Separación clara de responsabilidades
* DTOs para requests/responses
* Manejo centralizado de excepciones
* Configuración externalizabl
Logging y Monitoreo
* Logs estructurados con prefijos (INVENTORY_UPDATE, STORE_SIMULATOR, etc.)
* Información de versiones en conflictos
* Estadísticas en tiempo real
* Health check endpoint
 Configuraciones Personalizables
En application.yml puedes ajustar:
* Intervalos del simulador (app.simulator.interval)
* Comportamiento de tiendas (app.simulator.stores)
* Límites de stock (app.inventory.min-stock, app.inventory.max-stock)
* Tamaño de cola de eventos (app.events.queue-size)
Extras Implementados
*  Cola de eventos concurrente para simulación distribuida
*  Estadísticas en tiempo real del inventario
*  Control dinámico del simulador via API
*  Health check endpoint para monitoreo
*  Logs estructurados para debugging
*  Tests de integración básicos
*  Documentación completa con ejemplos
CHECKLIST COMPLETO DE ARCHIVOS
Estructura del Proyecto
inventory-management/
--- -- pom.xml
--- -- README.md  
--- -- INSTRUCCIONES.md (creado por script)
--- src/main/java/com/inventory/
-   --- -- InventoryApplication.java
-   --- config/
-   -   --- -- DatabaseConfig.java
-   --- controller/
-   -   --- -- InventoryController.java
-   --- dto/
-   -   --- -- InventoryUpdateRequest.java
-   -   --- -- InventoryResponse.java
-   -   --- -- InventoryUpdateEvent.java
-   --- entity/
-   -   --- -- InventoryItem.java
-   --- exception/
-   -   --- -- GlobalExceptionHandler.java
-   -   --- -- ItemNotFoundException.java
-   -   --- -- ConcurrencyException.java
-   -   --- -- InsufficientStockException.java
-   -   --- -- InvalidOperationException.java
-   --- repository/
-   -   --- -- InventoryRepository.java
-   --- service/
-       --- -- InventoryService.java
-       --- -- StoreSimulatorService.java
--- src/main/resources/
-   --- -- application.yml
-   --- -- data.sql
--- src/test/java/com/inventory/
    --- -- InventoryApplicationTests.java
