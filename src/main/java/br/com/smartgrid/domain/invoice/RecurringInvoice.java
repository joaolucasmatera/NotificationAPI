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
 * Fatura recorrente para clientes residenciais.
 * // [HERANÇA] - estende Invoice
 * // [POLIMORFISMO] - implementa calculateFinalAmount() de forma específica
 */
@Entity
@DiscriminatorValue("RECURRING")
public class RecurringInvoice extends Invoice {

    private String frequency;

    // Construtores
    public RecurringInvoice() {
    }

    public RecurringInvoice(String frequency) {
        this.frequency = frequency;
    }

    // Getters e Setters
    public String getFrequency() {
        return frequency;
    }

    public void setFrequency(String frequency) {
        this.frequency = frequency;
    }

    /**
     * Calcula o valor final aplicando desconto por frequência.
     * // [POLIMORFISMO] - implementação específica para faturas recorrentes
     *
     * @return valor final com desconto de 5% por frequência mensal
     */
    @Override
    public BigDecimal calculateFinalAmount() {
        BigDecimal finalAmount = getTotalAmount();

        if ("mensal".equalsIgnoreCase(frequency)) {
            finalAmount = finalAmount.multiply(new BigDecimal("0.95")); // desconto de 5%
        } else if ("trimestral".equalsIgnoreCase(frequency)) {
            finalAmount = finalAmount.multiply(new BigDecimal("0.90")); // desconto de 10%
        }

        return finalAmount;
    }

    /**
     * Gera a próxima fatura recorrente baseada nesta.
     *
     * @return nova RecurringInvoice com valores iniciais
     */
    public RecurringInvoice generateNext() {
        RecurringInvoice next = new RecurringInvoice();
        next.setConsumerId(this.getConsumerId());
        next.setTotalAmount(this.getTotalAmount());
        next.setConsumptionKwh(this.getConsumptionKwh());
        next.setProfile(this.getProfile());
        next.setBandeira(this.getBandeira());
        next.setOutliers(this.getOutliers());
        next.setFrequency(this.frequency);
        return next;
    }

    /**
     * Retorna um builder para criação fluente de RecurringInvoice.
     *
     * @return novo builder
     */
    public static RecurringInvoiceBuilder builder() {
        return new RecurringInvoiceBuilder();
    }

    /**
     * Retorna um builder com os valores desta fatura.
     *
     * @return builder populado com os valores atuais
     */
    public RecurringInvoiceBuilder toSpecificBuilder() {
        return new RecurringInvoiceBuilder()
            .id(this.getId())
            .consumerId(this.getConsumerId())
            .totalAmount(this.getTotalAmount())
            .consumptionKwh(this.getConsumptionKwh())
            .profile(this.getProfile())
            .bandeira(this.getBandeira())
            .outliers(this.getOutliers())
            .generatedAt(this.getGeneratedAt())
            .status(this.getStatus())
            .collectionPolicy(this.getCollectionPolicy())
            .items(new ArrayList<>(this.getItems()))
            .frequency(this.frequency);
    }

    /**
     * Builder fluente para RecurringInvoice.
     */
    public static class RecurringInvoiceBuilder {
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
        private String frequency;

        public RecurringInvoiceBuilder id(Long id) {
            this.id = id;
            return this;
        }

        public RecurringInvoiceBuilder consumerId(String consumerId) {
            this.consumerId = consumerId;
            return this;
        }

        public RecurringInvoiceBuilder totalAmount(BigDecimal totalAmount) {
            this.totalAmount = totalAmount;
            return this;
        }

        public RecurringInvoiceBuilder consumptionKwh(BigDecimal consumptionKwh) {
            this.consumptionKwh = consumptionKwh;
            return this;
        }

        public RecurringInvoiceBuilder profile(String profile) {
            this.profile = profile;
            return this;
        }

        public RecurringInvoiceBuilder bandeira(String bandeira) {
            this.bandeira = bandeira;
            return this;
        }

        public RecurringInvoiceBuilder outliers(Integer outliers) {
            this.outliers = outliers;
            return this;
        }

        public RecurringInvoiceBuilder generatedAt(LocalDateTime generatedAt) {
            this.generatedAt = generatedAt;
            return this;
        }

        public RecurringInvoiceBuilder status(InvoiceStatus status) {
            this.status = status;
            return this;
        }

        public RecurringInvoiceBuilder collectionPolicy(CollectionPolicy collectionPolicy) {
            this.collectionPolicy = collectionPolicy;
            return this;
        }

        public RecurringInvoiceBuilder items(List<InvoiceItem> items) {
            this.items = items != null ? items : new ArrayList<>();
            return this;
        }

        public RecurringInvoiceBuilder frequency(String frequency) {
            this.frequency = frequency;
            return this;
        }

        public RecurringInvoice build() {
            RecurringInvoice invoice = new RecurringInvoice(frequency);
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


