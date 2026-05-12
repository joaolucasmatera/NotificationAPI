package br.com.smartgrid.domain.invoice;

import br.com.smartgrid.domain.status.InvoiceStatus;
import br.com.smartgrid.policy.CollectionPolicy;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Fatura única para clientes industriais.
 * // [HERANÇA] - estende Invoice
 * // [POLIMORFISMO] - implementa calculateFinalAmount() de forma específica
 */
@Entity
@DiscriminatorValue("ONETIME")
public class OneTimeInvoice extends Invoice {

    private BigDecimal discountRate;

    // Construtores
    public OneTimeInvoice() {
    }

    public OneTimeInvoice(BigDecimal discountRate) {
        this.discountRate = discountRate;
    }

    // Getters e Setters
    public BigDecimal getDiscountRate() {
        return discountRate;
    }

    public void setDiscountRate(BigDecimal discountRate) {
        this.discountRate = discountRate;
    }

    /**
     * Calcula o valor final aplicando desconto industrial se elegível.
     * // [POLIMORFISMO] - implementação específica para faturas industriais
     *
     * @return valor final com desconto aplicado se elegível
     */
    @Override
    public BigDecimal calculateFinalAmount() {
        BigDecimal finalAmount = getTotalAmount();

        if (isEligibleForDiscount()) {
            BigDecimal discount = finalAmount.multiply(discountRate);
            finalAmount = finalAmount.subtract(discount);
        }

        return finalAmount;
    }

    /**
     * Verifica se a fatura é elegível para desconto.
     * Elegível se: consumo > 500 kWh OU número de outliers é 0
     *
     * @return true se elegível, false caso contrário
     */
    public boolean isEligibleForDiscount() {
        if (discountRate == null || discountRate.compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }

        BigDecimal consumptionKwh = getConsumptionKwh();
        Integer outliers = getOutliers();

        boolean highConsumption = consumptionKwh != null && consumptionKwh.compareTo(new BigDecimal("500")) > 0;
        boolean noOutliers = outliers != null && outliers == 0;

        return highConsumption || noOutliers;
    }

    /**
     * Retorna um builder para criação fluente de OneTimeInvoice.
     *
     * @return novo builder
     */
    public static OneTimeInvoiceBuilder builder() {
        return new OneTimeInvoiceBuilder();
    }

    /**
     * Builder fluente para OneTimeInvoice.
     */
    public static class OneTimeInvoiceBuilder {
        private Long id;
        private String consumerId;
        private BigDecimal totalAmount;
        private BigDecimal consumptionKwh;
        private String profile;
        private String bandeira;
        private Integer outliers;
        private LocalDateTime generatedAt;
        private InvoiceStatus status = InvoiceStatus.PENDING;
        private CollectionPolicy collectionPolicy;
        private List<InvoiceItem> items = new ArrayList<>();
        private BigDecimal discountRate;

        public OneTimeInvoiceBuilder id(Long id) {
            this.id = id;
            return this;
        }

        public OneTimeInvoiceBuilder consumerId(String consumerId) {
            this.consumerId = consumerId;
            return this;
        }

        public OneTimeInvoiceBuilder totalAmount(BigDecimal totalAmount) {
            this.totalAmount = totalAmount;
            return this;
        }

        public OneTimeInvoiceBuilder consumptionKwh(BigDecimal consumptionKwh) {
            this.consumptionKwh = consumptionKwh;
            return this;
        }

        public OneTimeInvoiceBuilder profile(String profile) {
            this.profile = profile;
            return this;
        }

        public OneTimeInvoiceBuilder bandeira(String bandeira) {
            this.bandeira = bandeira;
            return this;
        }

        public OneTimeInvoiceBuilder outliers(Integer outliers) {
            this.outliers = outliers;
            return this;
        }

        public OneTimeInvoiceBuilder generatedAt(LocalDateTime generatedAt) {
            this.generatedAt = generatedAt;
            return this;
        }

        public OneTimeInvoiceBuilder status(InvoiceStatus status) {
            this.status = status;
            return this;
        }

        public OneTimeInvoiceBuilder collectionPolicy(CollectionPolicy collectionPolicy) {
            this.collectionPolicy = collectionPolicy;
            return this;
        }

        public OneTimeInvoiceBuilder items(List<InvoiceItem> items) {
            this.items = items != null ? items : new ArrayList<>();
            return this;
        }

        public OneTimeInvoiceBuilder discountRate(BigDecimal discountRate) {
            this.discountRate = discountRate;
            return this;
        }

        public OneTimeInvoice build() {
            OneTimeInvoice invoice = new OneTimeInvoice(discountRate);
            invoice.setId(id);
            invoice.setConsumerId(consumerId);
            invoice.setTotalAmount(totalAmount);
            invoice.setConsumptionKwh(consumptionKwh);
            invoice.setProfile(profile);
            invoice.setBandeira(bandeira);
            invoice.setOutliers(outliers);
            invoice.setGeneratedAt(generatedAt);
            invoice.setStatus(status);
            invoice.setCollectionPolicy(collectionPolicy);
            if (items != null) {
                invoice.setItems(items);
            }
            return invoice;
        }
    }
}


