package br.com.smartgrid.domain.invoice;

import jakarta.persistence.*;

import java.math.BigDecimal;

/**
 * Representa um item de uma fatura.
 * // [COMPOSIÇÃO] - Invoice contém uma coleção de InvoiceItems
 * // [ENCAPSULAMENTO] - dados protegidos com getters
 */
@Entity
@Table(name = "invoice_items")
public class InvoiceItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // [ENCAPSULAMENTO] - foreign key referencia a fatura pai
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "invoice_id", nullable = false)
    private Invoice invoice;

    private String description;

    private Integer quantity;

    private BigDecimal unitPrice;

    // Construtores
    public InvoiceItem() {
    }

    public InvoiceItem(Long id, Invoice invoice, String description, Integer quantity, BigDecimal unitPrice) {
        this.id = id;
        this.invoice = invoice;
        this.description = description;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    // Getters e Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Invoice getInvoice() { return invoice; }
    public void setInvoice(Invoice invoice) { this.invoice = invoice; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }

    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }

    /**
     * Calcula o subtotal do item (quantidade * preço unitário).
     *
     * @return subtotal do item
     */
    public BigDecimal getSubtotal() {
        if (quantity == null || unitPrice == null) {
            return BigDecimal.ZERO;
        }
        return unitPrice.multiply(new BigDecimal(quantity));
    }
}


