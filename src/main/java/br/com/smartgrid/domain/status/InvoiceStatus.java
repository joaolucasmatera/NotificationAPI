package br.com.smartgrid.domain.status;

/**
 * Enum que representa os estados possíveis de uma fatura.
 * Implementa validação de transições de estado.
 * // [ENCAPSULAMENTO] - estados encapsulados em enum
 */
public enum InvoiceStatus {
    PENDING,
    OVERDUE,
    PAID,
    CANCELLED;

    /**
     * Valida se é possível fazer transição do estado atual para o próximo.
     * // [ABSTRAÇÃO] - lógica de transição encapsulada
     *
     * @param next próximo estado desejado
     * @return true se a transição é válida, false caso contrário
     */
    public boolean canTransitionTo(InvoiceStatus next) {
        if (next == null) {
            return false;
        }

        // Estados terminais não fazem transições
        if (this == PAID || this == CANCELLED) {
            return false;
        }

        // PENDING pode transicionar para OVERDUE ou CANCELLED
        if (this == PENDING) {
            return next == OVERDUE || next == CANCELLED;
        }

        // OVERDUE pode transicionar para PAID ou CANCELLED
        if (this == OVERDUE) {
            return next == PAID || next == CANCELLED;
        }

        return false;
    }
}


