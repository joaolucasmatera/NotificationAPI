package br.com.smartgrid.event;

import br.com.smartgrid.domain.status.InvoiceStatus;
import org.springframework.context.ApplicationEvent;

import java.math.BigDecimal;

/**
 * Evento disparado quando o estado de uma fatura muda.
 * // [ABSTRAÇÃO] - encapsula as informações de mudança de estado
 */
public class InvoiceStatusChangedEvent extends ApplicationEvent {

    private final Long invoiceId;
    private final String consumerId;
    private final InvoiceStatus oldStatus;
    private final InvoiceStatus newStatus;
    private final BigDecimal totalAmount;

    public InvoiceStatusChangedEvent(
            Object source,
            Long invoiceId,
            String consumerId,
            InvoiceStatus oldStatus,
            InvoiceStatus newStatus,
            BigDecimal totalAmount) {
        super(source);
        this.invoiceId = invoiceId;
        this.consumerId = consumerId;
        this.oldStatus = oldStatus;
        this.newStatus = newStatus;
        this.totalAmount = totalAmount;
    }

    public Long getInvoiceId() { return invoiceId; }
    public String getConsumerId() { return consumerId; }
    public InvoiceStatus getOldStatus() { return oldStatus; }
    public InvoiceStatus getNewStatus() { return newStatus; }
    public BigDecimal getTotalAmount() { return totalAmount; }
}


