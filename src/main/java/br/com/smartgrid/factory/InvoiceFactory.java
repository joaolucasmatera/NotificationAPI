package br.com.smartgrid.factory;

import br.com.smartgrid.domain.invoice.*;
import br.com.smartgrid.dto.InvoiceDTO;
import br.com.smartgrid.policy.CollectionPolicy;

/**
 * Factory para criar instâncias corretas de Invoice baseado no profile.
 * // [ABSTRAÇÃO] - encapsula a lógica de criação
 * // [POLIMORFISMO] - retorna diferentes tipos de Invoice
 */
public class InvoiceFactory {

    /**
     * Cria uma fatura do tipo correto baseado no profile.
     * // [ABSTRAÇÃO] - cliente não precisa saber qual tipo está sendo criado
     *
     * @param dto dados da fatura
     * @param policy política de cobrança a ser aplicada
     * @return instância apropriada de Invoice (nunca nula)
     * @throws IllegalArgumentException se o profile é desconhecido
     */
    public static Invoice create(InvoiceDTO dto, CollectionPolicy policy) {
        if (dto == null) {
            throw new IllegalArgumentException("InvoiceDTO não pode ser nulo");
        }

        if (policy == null) {
            throw new IllegalArgumentException("CollectionPolicy não pode ser nula");
        }

        String profile = dto.getProfile();
        Invoice invoice;

        // // [POLIMORFISMO] - seleção do tipo baseado em profile
        if ("residencial".equalsIgnoreCase(profile)) {
            RecurringInvoice recurring = new RecurringInvoice();
            recurring.setConsumerId(dto.getConsumerId());
            recurring.setTotalAmount(dto.getTotalAmount());
            recurring.setConsumptionKwh(dto.getConsumptionKwh());
            recurring.setProfile(profile);
            recurring.setBandeira(dto.getBandeira());
            recurring.setOutliers(dto.getOutliers());
            recurring.setGeneratedAt(dto.getGeneratedAt());
            recurring.setFrequency("mensal");
            invoice = recurring;
        } else if ("comercial".equalsIgnoreCase(profile)) {
            InstallmentInvoice installment = new InstallmentInvoice();
            installment.setConsumerId(dto.getConsumerId());
            installment.setTotalAmount(dto.getTotalAmount());
            installment.setConsumptionKwh(dto.getConsumptionKwh());
            installment.setProfile(profile);
            installment.setBandeira(dto.getBandeira());
            installment.setOutliers(dto.getOutliers());
            installment.setGeneratedAt(dto.getGeneratedAt());
            installment.setTotalInstallments(3);
            installment.setPaidInstallments(0);
            invoice = installment;
        } else if ("industrial".equalsIgnoreCase(profile)) {
            OneTimeInvoice oneTime = new OneTimeInvoice();
            oneTime.setConsumerId(dto.getConsumerId());
            oneTime.setTotalAmount(dto.getTotalAmount());
            oneTime.setConsumptionKwh(dto.getConsumptionKwh());
            oneTime.setProfile(profile);
            oneTime.setBandeira(dto.getBandeira());
            oneTime.setOutliers(dto.getOutliers());
            oneTime.setGeneratedAt(dto.getGeneratedAt());
            oneTime.setDiscountRate(new java.math.BigDecimal("0.05"));
            invoice = oneTime;
        } else {
            throw new IllegalArgumentException(
                String.format("Perfil desconhecido: %s. Use 'residencial', 'comercial' ou 'industrial'", profile)
            );
        }

        invoice.setCollectionPolicy(policy);
        return invoice;
    }
}


