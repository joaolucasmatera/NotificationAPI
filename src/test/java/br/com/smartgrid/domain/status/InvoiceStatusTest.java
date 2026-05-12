package br.com.smartgrid.domain.status;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testes para validação de transições de estado.
 */
@DisplayName("InvoiceStatus - Validação de Transições")
class InvoiceStatusTest {

    @Test
    @DisplayName("PENDING pode transicionar para OVERDUE")
    void testPendingToOverdue() {
        assertTrue(InvoiceStatus.PENDING.canTransitionTo(InvoiceStatus.OVERDUE));
    }

    @Test
    @DisplayName("PENDING pode transicionar para CANCELLED")
    void testPendingToCancelled() {
        assertTrue(InvoiceStatus.PENDING.canTransitionTo(InvoiceStatus.CANCELLED));
    }

    @Test
    @DisplayName("PENDING não pode transicionar para PAID")
    void testPendingToPaid() {
        assertFalse(InvoiceStatus.PENDING.canTransitionTo(InvoiceStatus.PAID));
    }

    @Test
    @DisplayName("OVERDUE pode transicionar para PAID")
    void testOverdueToPaid() {
        assertTrue(InvoiceStatus.OVERDUE.canTransitionTo(InvoiceStatus.PAID));
    }

    @Test
    @DisplayName("OVERDUE pode transicionar para CANCELLED")
    void testOverdueToCancelled() {
        assertTrue(InvoiceStatus.OVERDUE.canTransitionTo(InvoiceStatus.CANCELLED));
    }

    @Test
    @DisplayName("OVERDUE não pode transicionar para PENDING")
    void testOverdueToPending() {
        assertFalse(InvoiceStatus.OVERDUE.canTransitionTo(InvoiceStatus.PENDING));
    }

    @Test
    @DisplayName("PAID é estado terminal - não pode transicionar")
    void testPaidIsTerminal() {
        assertFalse(InvoiceStatus.PAID.canTransitionTo(InvoiceStatus.OVERDUE));
        assertFalse(InvoiceStatus.PAID.canTransitionTo(InvoiceStatus.PENDING));
        assertFalse(InvoiceStatus.PAID.canTransitionTo(InvoiceStatus.CANCELLED));
    }

    @Test
    @DisplayName("CANCELLED é estado terminal - não pode transicionar")
    void testCancelledIsTerminal() {
        assertFalse(InvoiceStatus.CANCELLED.canTransitionTo(InvoiceStatus.PENDING));
        assertFalse(InvoiceStatus.CANCELLED.canTransitionTo(InvoiceStatus.OVERDUE));
        assertFalse(InvoiceStatus.CANCELLED.canTransitionTo(InvoiceStatus.PAID));
    }

    @Test
    @DisplayName("Transição para null retorna false")
    void testTransitionToNull() {
        assertFalse(InvoiceStatus.PENDING.canTransitionTo(null));
    }
}


