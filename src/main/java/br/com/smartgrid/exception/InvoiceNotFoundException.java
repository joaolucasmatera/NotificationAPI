package br.com.smartgrid.exception;

/**
 * Exceção lançada quando uma fatura não é encontrada.
 */
public class InvoiceNotFoundException extends RuntimeException {

    public InvoiceNotFoundException(String message) {
        super(message);
    }

    public InvoiceNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}


