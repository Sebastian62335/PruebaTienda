
package com.inventory.exception;

import jakarta.persistence.OptimisticLockException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Manejador global de excepciones para la aplicación.
 * <p>
 * Centraliza el manejo de errores y garantiza respuestas HTTP consistentes
 * con información detallada para debugging y códigos de estado apropiados.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * Maneja excepciones cuando un item no es encontrado.
     */
    @ExceptionHandler(ItemNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleItemNotFound(
            ItemNotFoundException ex, WebRequest request) {

        logger.warn("Item no encontrado: {}", ex.getMessage());

        Map<String, Object> response = createErrorResponse(
                HttpStatus.NOT_FOUND.value(),
                "Item no encontrado",
                ex.getMessage(),
                request.getDescription(false)
        );

        response.put("itemId", ex.getItemId());

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    /**
     * Maneja conflictos de concurrencia optimista.
     */
    @ExceptionHandler({ConcurrencyException.class, OptimisticLockException.class})
    public ResponseEntity<Map<String, Object>> handleConcurrencyConflict(
            Exception ex, WebRequest request) {

        logger.warn("Conflicto de concurrencia detectado: {}", ex.getMessage());

        Map<String, Object> response = createErrorResponse(
                HttpStatus.CONFLICT.value(),
                "Conflicto de concurrencia",
                "El item fue modificado por otra transacción. Por favor, obtenga la versión más reciente e intente nuevamente.",
                request.getDescription(false)
        );

        // Información adicional si es ConcurrencyException
        if (ex instanceof ConcurrencyException concEx) {
            response.put("itemId", concEx.getItemId());
            if (concEx.getExpectedVersion() != null) {
                response.put("expectedVersion", concEx.getExpectedVersion());
                response.put("actualVersion", concEx.getActualVersion());
            }
        }

        return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
    }

    /**
     * Maneja errores de stock insuficiente.
     */
    @ExceptionHandler(InsufficientStockException.class)
    public ResponseEntity<Map<String, Object>> handleInsufficientStock(
            InsufficientStockException ex, WebRequest request) {

        logger.warn("Stock insuficiente: {}", ex.getMessage());

        Map<String, Object> response = createErrorResponse(
                HttpStatus.BAD_REQUEST.value(),
                "Stock insuficiente",
                ex.getMessage(),
                request.getDescription(false)
        );

        response.put("itemId", ex.getItemId());
        response.put("requestedQuantity", ex.getRequestedQuantity());
        response.put("availableStock", ex.getAvailableStock());

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    /**
     * Maneja operaciones inválidas.
     */
    @ExceptionHandler(InvalidOperationException.class)
    public ResponseEntity<Map<String, Object>> handleInvalidOperation(
            InvalidOperationException ex, WebRequest request) {

        logger.warn("Operación inválida: {}", ex.getMessage());

        Map<String, Object> response = createErrorResponse(
                HttpStatus.BAD_REQUEST.value(),
                "Operación inválida",
                ex.getMessage(),
                request.getDescription(false)
        );

        response.put("operation", ex.getOperation());
        response.put("reason", ex.getReason());

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    /**
     * Maneja errores de validación de datos de entrada.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationErrors(
            MethodArgumentNotValidException ex, WebRequest request) {

        logger.warn("Errores de validación: {}", ex.getMessage());

        Map<String, Object> response = createErrorResponse(
                HttpStatus.BAD_REQUEST.value(),
                "Datos de entrada inválidos",
                "Los datos proporcionados no cumplen con los requisitos de validación",
                request.getDescription(false)
        );

        Map<String, String> fieldErrors = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error ->
                fieldErrors.put(error.getField(), error.getDefaultMessage())
        );
        response.put("fieldErrors", fieldErrors);

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    /**
     * Maneja excepciones genéricas no contempladas específicamente.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGenericException(
            Exception ex, WebRequest request) {

        logger.error("Error interno del servidor: ", ex);

        Map<String, Object> response = createErrorResponse(
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                "Error interno del servidor",
                "Ocurrió un error inesperado. Por favor, contacte al administrador del sistema.",
                request.getDescription(false)
        );

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }

    /**
     * Crea una respuesta de error estandarizada.
     */
    private Map<String, Object> createErrorResponse(int status, String error, String message, String path) {
        Map<String, Object> response = new HashMap<>();
        response.put("timestamp", LocalDateTime.now().toString());
        response.put("status", status);
        response.put("error", error);
        response.put("message", message);
        response.put("path", path.replace("uri=", ""));
        return response;
    }
}