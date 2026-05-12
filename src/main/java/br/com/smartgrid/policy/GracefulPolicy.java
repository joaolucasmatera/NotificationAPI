package br.com.smartgrid.policy;

import br.com.smartgrid.domain.invoice.Invoice;

/**
 * Política graciosa de cobrança.
 * Fornece 7 dias de graça, nunca bloqueia (apenas notifica).
 * // [POLIMORFISMO] - implementação específica de CollectionPolicy
 */
public class GracefulPolicy implements CollectionPolicy {

    private static final int GRACE_DAYS = 7;

    @Override
    public boolean shouldBlock(Invoice invoice) {
        // Política graciosa nunca bloqueia, apenas notifica
        return false;
    }

    @Override
    public int getGraceDays() {
        return GRACE_DAYS;
    }

    @Override
    public String getPolicyName() {
        return "GRACEFUL";
    }
}


