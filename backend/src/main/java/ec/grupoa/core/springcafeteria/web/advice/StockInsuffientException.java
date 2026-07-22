package ec.grupoa.core.springcafeteria.web.advice;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class StockInsuffientException extends RuntimeException {
    public StockInsuffientException(String message) {
        super(message);
    }

    public StockInsuffientException(String message, Throwable cause) {
        super(message, cause);
    }
}

