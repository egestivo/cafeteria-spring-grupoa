package ec.grupoa.core.springcafeteria.web.advice;

public class StockAgotadoException extends RuntimeException {
    public StockAgotadoException(String message) {
        super(message);
    }
}
