package ec.grupoa.core.springcafeteria.web.advice;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class PedidoClosedException extends RuntimeException {
    public PedidoClosedException(String message) {
        super(message);
    }

    public PedidoClosedException(String message, Throwable cause) {
        super(message, cause);
    }
}

