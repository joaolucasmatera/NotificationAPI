package br.com.smartgrid.policy;

import br.com.smartgrid.domain.invoice.Invoice;

/**
 * Interface que define a estratégia de cobrança para uma fatura.
 * // [ABSTRAÇÃO] - contrato que deve ser implementado
 * // [POLIMORFISMO] - diferentes políticas com comportamentos diferentes
 */
public interface CollectionPolicy {

    /**
     * Determina se uma fatura deve ser bloqueada baseado na política.
     *
     * @param invoice a fatura a ser avaliada
     * @return true se deve bloquear, false caso contrário
     */
    boolean shouldBlock(Invoice invoice);

    /**
     * Retorna o número de dias de graça para a política.
     *
     * @return dias de graça
     */
    int getGraceDays();

    /**
     * Retorna o nome da política.
     *
     * @return nome da política
     */
    String getPolicyName();
}


