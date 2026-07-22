package ec.grupoa.core.springcafeteria.web.advice;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class InactiveResourceException extends RuntimeException {
    public InactiveResourceException(String message) {
        super(message);
    }

    public InactiveResourceException(String message, Throwable cause) {
        super(message, cause);
    }
}

