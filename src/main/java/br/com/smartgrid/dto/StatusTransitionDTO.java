package br.com.smartgrid.dto;

import br.com.smartgrid.domain.status.InvoiceStatus;

/**
 * DTO para requisição de transição de estado.
 */
public class StatusTransitionDTO {

    private InvoiceStatus newStatus;

    public StatusTransitionDTO() {
    }

    public StatusTransitionDTO(InvoiceStatus newStatus) {
        this.newStatus = newStatus;
    }

    public InvoiceStatus getNewStatus() {
        return newStatus;
    }

    public void setNewStatus(InvoiceStatus newStatus) {
        this.newStatus = newStatus;
    }
}


