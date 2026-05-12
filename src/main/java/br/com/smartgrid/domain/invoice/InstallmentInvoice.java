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
 * Fatura parcelada para clientes comerciais.
 * // [HERANÇA] - estende Invoice
 * // [POLIMORFISMO] - implementa calculateFinalAmount() de forma específica
 */
@Entity
@DiscriminatorValue("INSTALLMENT")
public class InstallmentInvoice extends Invoice {

    private Integer totalInstallments;

    private Integer paidInstallments;

    // Construtores
    public InstallmentInvoice() {
    }

    public InstallmentInvoice(Integer totalInstallments, Integer paidInstallments) {
        this.totalInstallments = totalInstallments;
        this.paidInstallments = paidInstallments;
    }

    // Getters e Setters
    public Integer getTotalInstallments() {
        return totalInstallments;
    }

    public void setTotalInstallments(Integer totalInstallments) {
        this.totalInstallments = totalInstallments;
    }

    public Integer getPaidInstallments() {
        return paidInstallments;
    }

    public void setPaidInstallments(Integer paidInstallments) {
        this.paidInstallments = paidInstallments;
    }

    /**
     * Calcula o valor final adicionando taxa de juros por parcelamento.
     * // [POLIMORFISMO] - implementação específica para faturas parceladas
     *
     * @return valor final com juros de 2% ao mês
     */
    @Override
    public BigDecimal calculateFinalAmount() {
        BigDecimal finalAmount = getTotalAmount();

        if (totalInstallments != null && totalInstallments > 0) {
            // taxa de 2% por mês de parcelamento
            BigDecimal interestRate = new BigDecimal("0.02").multiply(
                new BigDecimal(totalInstallments - 1)
            );
            finalAmount = finalAmount.multiply(BigDecimal.ONE.add(interestRate));
        }

        return finalAmount;
    }

    /**
     * Calcula o saldo remanescente da fatura.
     *
     * @return saldo a pagar
     */
    public BigDecimal getRemainingBalance() {
        if (totalInstallments == null || paidInstallments == null || totalInstallments == 0) {
            return BigDecimal.ZERO;
        }

        BigDecimal finalAmount = calculateFinalAmount();
        BigDecimal installmentValue = finalAmount.divide(
            new BigDecimal(totalInstallments),
            2,
            java.math.RoundingMode.HALF_UP
        );

        return installmentValue.multiply(new BigDecimal(totalInstallments - paidInstallments));
    }

    /**
     * Registra o pagamento de uma parcela.
     *
     * @return saldo remanescente após o pagamento
     */
    public BigDecimal payInstallment() {
        if (paidInstallments != null && paidInstallments < totalInstallments) {
            paidInstallments++;
        }
        return getRemainingBalance();
    }

    /**
     * Retorna um builder para criação fluente de InstallmentInvoice.
     *
     * @return novo builder
     */
    public static InstallmentInvoiceBuilder builder() {
        return new InstallmentInvoiceBuilder();
    }

    /**
     * Retorna um builder com os valores desta fatura.
     *
     * @return builder populado com os valores atuais
     */
    public InstallmentInvoiceBuilder toSpecificBuilder() {
        return new InstallmentInvoiceBuilder()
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
            .totalInstallments(this.totalInstallments)
            .paidInstallments(this.paidInstallments);
    }

    /**
     * Builder fluente para InstallmentInvoice.
     */
    public static class InstallmentInvoiceBuilder {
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
        private Integer totalInstallments;
        private Integer paidInstallments;

        public InstallmentInvoiceBuilder id(Long id) {
            this.id = id;
            return this;
        }

        public InstallmentInvoiceBuilder consumerId(String consumerId) {
            this.consumerId = consumerId;
            return this;
        }

        public InstallmentInvoiceBuilder totalAmount(BigDecimal totalAmount) {
            this.totalAmount = totalAmount;
            return this;
        }

        public InstallmentInvoiceBuilder consumptionKwh(BigDecimal consumptionKwh) {
            this.consumptionKwh = consumptionKwh;
            return this;
        }

        public InstallmentInvoiceBuilder profile(String profile) {
            this.profile = profile;
            return this;
        }

        public InstallmentInvoiceBuilder bandeira(String bandeira) {
            this.bandeira = bandeira;
            return this;
        }

        public InstallmentInvoiceBuilder outliers(Integer outliers) {
            this.outliers = outliers;
            return this;
        }

        public InstallmentInvoiceBuilder generatedAt(LocalDateTime generatedAt) {
            this.generatedAt = generatedAt;
            return this;
        }

        public InstallmentInvoiceBuilder status(InvoiceStatus status) {
            this.status = status;
            return this;
        }

        public InstallmentInvoiceBuilder collectionPolicy(CollectionPolicy collectionPolicy) {
            this.collectionPolicy = collectionPolicy;
            return this;
        }

        public InstallmentInvoiceBuilder items(List<InvoiceItem> items) {
            this.items = items != null ? items : new ArrayList<>();
            return this;
        }

        public InstallmentInvoiceBuilder totalInstallments(Integer totalInstallments) {
            this.totalInstallments = totalInstallments;
            return this;
        }

        public InstallmentInvoiceBuilder paidInstallments(Integer paidInstallments) {
            this.paidInstallments = paidInstallments;
            return this;
        }

        public InstallmentInvoice build() {
            InstallmentInvoice invoice = new InstallmentInvoice(totalInstallments, paidInstallments);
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


