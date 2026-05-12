package br.com.smartgrid.policy;

import br.com.smartgrid.domain.invoice.Invoice;

/**
 * Política VIP de cobrança.
 * Fornece prazo infinito (Integer.MAX_VALUE), nunca bloqueia, apenas notifica.
 * // [POLIMORFISMO] - implementação específica de CollectionPolicy
 */
public class VIPPolicy implements CollectionPolicy {

    private static final int GRACE_DAYS = Integer.MAX_VALUE;

    @Override
    public boolean shouldBlock(Invoice invoice) {
        // Política VIP nunca bloqueia, apenas notifica
        return false;
    }

    @Override
    public int getGraceDays() {
        return GRACE_DAYS;
    }

    @Override
    public String getPolicyName() {
        return "VIP";
    }
}


