package br.com.smartgrid.exception;

/**
 * Exceção lançada quando há uma tentativa de transição de estado inválida.
 */
public class InvalidStatusTransitionException extends RuntimeException {

    public InvalidStatusTransitionException(String message) {
        super(message);
    }

    public InvalidStatusTransitionException(String message, Throwable cause) {
        super(message, cause);
    }
}


