package br.com.smartgrid.domain.invoice;

import br.com.smartgrid.domain.status.InvoiceStatus;
import br.com.smartgrid.exception.InvalidStatusTransitionException;
import br.com.smartgrid.policy.CollectionPolicy;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Classe abstrata base para todas as faturas.
 * // [HERANÇA] - base class para RecurringInvoice, InstallmentInvoice, OneTimeInvoice
 * // [ABSTRAÇÃO] - método calculateFinalAmount() é abstrato
 * // [POLIMORFISMO] - cada subclasse sobrescreve calculateFinalAmount() e applyPolicy()
 * // [ENCAPSULAMENTO] - status só pode ser alterado via transitionTo()
 * // [COMPOSIÇÃO] - contém uma lista de InvoiceItems
 */
@Entity
@Table(name = "invoices")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "invoice_type", discriminatorType = DiscriminatorType.STRING)
public abstract class Invoice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String consumerId;

    private BigDecimal totalAmount;

    private BigDecimal consumptionKwh;

    private String profile;

    private String bandeira;

    private Integer outliers;

    private LocalDateTime generatedAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private InvoiceStatus status = InvoiceStatus.PENDING;

    // // [COMPOSIÇÃO] - referência à política de cobrança
    @Transient
    private CollectionPolicy collectionPolicy;

    // // [COMPOSIÇÃO] - lista de itens que compõem a fatura
    @OneToMany(mappedBy = "invoice", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<InvoiceItem> items = new ArrayList<>();

    // Construtores
    public Invoice() {
    }

    public Invoice(Long id, String consumerId, BigDecimal totalAmount, BigDecimal consumptionKwh,
                   String profile, String bandeira, Integer outliers, LocalDateTime generatedAt,
                   InvoiceStatus status, CollectionPolicy collectionPolicy, List<InvoiceItem> items) {
        this.id = id;
        this.consumerId = consumerId;
        this.totalAmount = totalAmount;
        this.consumptionKwh = consumptionKwh;
        this.profile = profile;
        this.bandeira = bandeira;
        this.outliers = outliers;
        this.generatedAt = generatedAt;
        this.status = status;
        this.collectionPolicy = collectionPolicy;
        this.items = items != null ? items : new ArrayList<>();
    }

    // Getters
    public Long getId() {
        return id;
    }

    public String getConsumerId() {
        return consumerId;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public BigDecimal getConsumptionKwh() {
        return consumptionKwh;
    }

    public String getProfile() {
        return profile;
    }

    public String getBandeira() {
        return bandeira;
    }

    public Integer getOutliers() {
        return outliers;
    }

    public LocalDateTime getGeneratedAt() {
        return generatedAt;
    }

    public InvoiceStatus getStatus() {
        return status;
    }

    public CollectionPolicy getCollectionPolicy() {
        return collectionPolicy;
    }

    public List<InvoiceItem> getItems() {
        return items;
    }

    // Setters
    public void setId(Long id) {
        this.id = id;
    }

    public void setConsumerId(String consumerId) {
        this.consumerId = consumerId;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public void setConsumptionKwh(BigDecimal consumptionKwh) {
        this.consumptionKwh = consumptionKwh;
    }

    public void setProfile(String profile) {
        this.profile = profile;
    }

    public void setBandeira(String bandeira) {
        this.bandeira = bandeira;
    }

    public void setOutliers(Integer outliers) {
        this.outliers = outliers;
    }

    public void setGeneratedAt(LocalDateTime generatedAt) {
        this.generatedAt = generatedAt;
    }

    public void setItems(List<InvoiceItem> items) {
        this.items = items;
    }

    public void setCollectionPolicy(CollectionPolicy policy) {
        this.collectionPolicy = policy;
    }

    public void setStatus(InvoiceStatus status) {
        this.status = status;
    }

    /**
     * Método abstrato que cada subclasse deve implementar para calcular o valor final.
     * // [ABSTRAÇÃO] - contrato que deve ser implementado
     *
     * @return valor final da fatura
     */
    public abstract BigDecimal calculateFinalAmount();

    /**
     * Aplica a política de cobrança à fatura.
     * // [POLIMORFISMO] - comportamento pode variar por subclasse
     *
     * @return true se a fatura foi bloqueada, false caso contrário
     */
    public boolean applyPolicy() {
        if (collectionPolicy == null) {
            return false;
        }
        return collectionPolicy.shouldBlock(this);
    }

    /**
     * Transiciona o estado da fatura de forma segura.
     * // [ENCAPSULAMENTO] - validação de transição encapsulada
     *
     * @param nextStatus novo estado desejado
     * @throws InvalidStatusTransitionException se a transição não é válida
     */
    public void transitionTo(InvoiceStatus nextStatus) {
        if (!status.canTransitionTo(nextStatus)) {
            throw new InvalidStatusTransitionException(
                String.format("Transição inválida de %s para %s", status, nextStatus)
            );
        }
        this.status = nextStatus;
    }

    /**
     * Adiciona um item à fatura.
     * // [COMPOSIÇÃO] - gerencia a coleção de itens
     *
     * @param item o item a ser adicionado
     */
    public void addItem(InvoiceItem item) {
        if (items == null) {
            items = new ArrayList<>();
        }
        item.setInvoice(this);
        items.add(item);
    }

    /**
     * Retorna um builder genérico para criar uma cópia desta fatura.
     * Este builder funciona polimorficamente para qualquer tipo de Invoice.
     *
     * @return um builder genérico configurável
     */
    public GenericInvoiceBuilder toBuilder() {
        return new GenericInvoiceBuilder(this);
    }

    /**
     * Builder genérico para qualquer tipo de fatura.
     * Mantém a referência à fatura original e permite modificar seus valores.
     */
    public static class GenericInvoiceBuilder {
        private final Invoice originalInvoice;
        private Long id;
        private String consumerId;
        private BigDecimal totalAmount;
        private BigDecimal consumptionKwh;
        private String profile;
        private String bandeira;
        private Integer outliers;
        private LocalDateTime generatedAt;
        private InvoiceStatus status;
        private CollectionPolicy collectionPolicy;
        private List<InvoiceItem> items;

        public GenericInvoiceBuilder(Invoice invoice) {
            this.originalInvoice = invoice;
            this.id = invoice.id;
            this.consumerId = invoice.consumerId;
            this.totalAmount = invoice.totalAmount;
            this.consumptionKwh = invoice.consumptionKwh;
            this.profile = invoice.profile;
            this.bandeira = invoice.bandeira;
            this.outliers = invoice.outliers;
            this.generatedAt = invoice.generatedAt;
            this.status = invoice.status;
            this.collectionPolicy = invoice.collectionPolicy;
            this.items = new ArrayList<>(invoice.items);
        }

        public GenericInvoiceBuilder id(Long id) {
            this.id = id;
            return this;
        }

        public GenericInvoiceBuilder consumerId(String consumerId) {
            this.consumerId = consumerId;
            return this;
        }

        public GenericInvoiceBuilder totalAmount(BigDecimal totalAmount) {
            this.totalAmount = totalAmount;
            return this;
        }

        public GenericInvoiceBuilder consumptionKwh(BigDecimal consumptionKwh) {
            this.consumptionKwh = consumptionKwh;
            return this;
        }

        public GenericInvoiceBuilder profile(String profile) {
            this.profile = profile;
            return this;
        }

        public GenericInvoiceBuilder bandeira(String bandeira) {
            this.bandeira = bandeira;
            return this;
        }

        public GenericInvoiceBuilder outliers(Integer outliers) {
            this.outliers = outliers;
            return this;
        }

        public GenericInvoiceBuilder generatedAt(LocalDateTime generatedAt) {
            this.generatedAt = generatedAt;
            return this;
        }

        public GenericInvoiceBuilder status(InvoiceStatus status) {
            this.status = status;
            return this;
        }

        public GenericInvoiceBuilder collectionPolicy(CollectionPolicy collectionPolicy) {
            this.collectionPolicy = collectionPolicy;
            return this;
        }

        public GenericInvoiceBuilder items(List<InvoiceItem> items) {
            this.items = items != null ? items : new ArrayList<>();
            return this;
        }

        /**
         * Constrói uma nova fatura do mesmo tipo, com os valores modificados.
         */
        public Invoice build() {
            // Copia os valores para a fatura original mantendo seu tipo
            originalInvoice.id = this.id;
            originalInvoice.consumerId = this.consumerId;
            originalInvoice.totalAmount = this.totalAmount;
            originalInvoice.consumptionKwh = this.consumptionKwh;
            originalInvoice.profile = this.profile;
            originalInvoice.bandeira = this.bandeira;
            originalInvoice.outliers = this.outliers;
            originalInvoice.generatedAt = this.generatedAt;
            originalInvoice.status = this.status;
            originalInvoice.collectionPolicy = this.collectionPolicy;
            originalInvoice.items = this.items;
            return originalInvoice;
        }
    }
}


