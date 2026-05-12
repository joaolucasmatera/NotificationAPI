package br.com.smartgrid.policy;

import br.com.smartgrid.domain.invoice.Invoice;
import br.com.smartgrid.domain.status.InvoiceStatus;

/**
 * Política agressiva de cobrança.
 * Bloqueia faturas com mais de 3 dias de atraso.
 * // [POLIMORFISMO] - implementação específica de CollectionPolicy
 */
public class AggressivePolicy implements CollectionPolicy {

    private static final int GRACE_DAYS = 3;

    @Override
    public boolean shouldBlock(Invoice invoice) {
        if (invoice.getStatus() != InvoiceStatus.OVERDUE) {
            return false;
        }
        
        long daysSinceOverdue = calculateDaysSinceOverdue(invoice);
        return daysSinceOverdue > GRACE_DAYS;
    }

    @Override
    public int getGraceDays() {
        return GRACE_DAYS;
    }

    @Override
    public String getPolicyName() {
        return "AGGRESSIVE";
    }

    private long calculateDaysSinceOverdue(Invoice invoice) {
        return java.time.temporal.ChronoUnit.DAYS.between(
            invoice.getGeneratedAt(),
            java.time.LocalDateTime.now()
        );
    }
}


