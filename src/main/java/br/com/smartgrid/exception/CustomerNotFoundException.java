package br.com.smartgrid.exception;

/**
 * Exceção lançada quando um cliente não é encontrado.
 */
public class CustomerNotFoundException extends RuntimeException {

    public CustomerNotFoundException(String message) {
        super(message);
    }

    public CustomerNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}


