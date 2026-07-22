package ec.grupoa.core.springcafeteria.web.advice;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler {

    // 404 de Negocio
    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<?> handleNotFound(NotFoundException ex){
        return error(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    // 409 (Duplicados, etc.)
    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<?> handleConflict(ConflictException ex){
        return error(HttpStatus.CONFLICT, ex.getMessage());
    }

    // 403 cuando el token existe, pero no pertenece a ese estudiante.
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<?> handleAccessDenied(AccessDeniedException ex){
        return error(HttpStatus.FORBIDDEN, ex.getMessage());
    }

    // ------ HANDLERS PARA VALIDACIONES DE ENTRADA ------

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<?> handleMethodArgumentNotValid(MethodArgumentNotValidException ex){
        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", LocalDateTime.now().toString());
        body.put("status", HttpStatus.BAD_REQUEST.value());
        body.put("message", "Error de validación en la petición");

        Map<String, String> errors = new HashMap<>();
        for(FieldError fe : ex.getBindingResult().getFieldErrors()){
            errors.put(fe.getField(), fe.getDefaultMessage());
        }
        body.put("errors", errors);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    // ---------------------------------------------------

    // Stock Agotado
    @ExceptionHandler(StockAgotadoException.class)
    public ResponseEntity<?> handleStockAgotado(StockAgotadoException ex){
        return error(HttpStatus.CONFLICT, ex.getMessage());
    }

    // Stock Insuficiente
    @ExceptionHandler(StockInsuffientException.class)
    public ResponseEntity<?> handleStockInsuffient(StockInsuffientException ex){
        return error(HttpStatus.CONFLICT, ex.getMessage());
    }

    // Pedido Cerrado
    @ExceptionHandler(PedidoClosedException.class)
    public ResponseEntity<?> handlePedidoClosed(PedidoClosedException ex){
        return error(HttpStatus.CONFLICT, ex.getMessage());
    }

    // Recurso Inactivo
    @ExceptionHandler(InactiveResourceException.class)
    public ResponseEntity<?> handleInactiveResource(InactiveResourceException ex){
        return error(HttpStatus.CONFLICT, ex.getMessage());
    }

    // Construir un mensaje estándar de tipo JSON
    private ResponseEntity<Map<String, Object>> error(HttpStatus status, String message){
        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", status.value());
        body.put("message", message);
        return ResponseEntity.status(status).body(body);
    }

}
