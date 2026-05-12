package br.com.smartgrid.dto;

import br.com.smartgrid.domain.status.InvoiceStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO para retornar dados de uma fatura.
 */
public class InvoiceResponseDTO {

    private Long id;
    private String consumerId;
    private String invoiceType;
    private BigDecimal totalAmount;
    private BigDecimal finalAmount;
    private BigDecimal consumptionKwh;
    private String profile;
    private String bandeira;
    private Integer outliers;
    private LocalDateTime generatedAt;
    private InvoiceStatus status;
    private String policyName;
    private String policyDetails;

    public InvoiceResponseDTO() {
    }

    public InvoiceResponseDTO(Long id, String consumerId, String invoiceType, BigDecimal totalAmount,
                             BigDecimal finalAmount, BigDecimal consumptionKwh, String profile, String bandeira,
                             Integer outliers, LocalDateTime generatedAt, InvoiceStatus status,
                             String policyName, String policyDetails) {
        this.id = id;
        this.consumerId = consumerId;
        this.invoiceType = invoiceType;
        this.totalAmount = totalAmount;
        this.finalAmount = finalAmount;
        this.consumptionKwh = consumptionKwh;
        this.profile = profile;
        this.bandeira = bandeira;
        this.outliers = outliers;
        this.generatedAt = generatedAt;
        this.status = status;
        this.policyName = policyName;
        this.policyDetails = policyDetails;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getConsumerId() { return consumerId; }
    public void setConsumerId(String consumerId) { this.consumerId = consumerId; }

    public String getInvoiceType() { return invoiceType; }
    public void setInvoiceType(String invoiceType) { this.invoiceType = invoiceType; }

    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }

    public BigDecimal getFinalAmount() { return finalAmount; }
    public void setFinalAmount(BigDecimal finalAmount) { this.finalAmount = finalAmount; }

    public BigDecimal getConsumptionKwh() { return consumptionKwh; }
    public void setConsumptionKwh(BigDecimal consumptionKwh) { this.consumptionKwh = consumptionKwh; }

    public String getProfile() { return profile; }
    public void setProfile(String profile) { this.profile = profile; }

    public String getBandeira() { return bandeira; }
    public void setBandeira(String bandeira) { this.bandeira = bandeira; }

    public Integer getOutliers() { return outliers; }
    public void setOutliers(Integer outliers) { this.outliers = outliers; }

    public LocalDateTime getGeneratedAt() { return generatedAt; }
    public void setGeneratedAt(LocalDateTime generatedAt) { this.generatedAt = generatedAt; }

    public InvoiceStatus getStatus() { return status; }
    public void setStatus(InvoiceStatus status) { this.status = status; }

    public String getPolicyName() { return policyName; }
    public void setPolicyName(String policyName) { this.policyName = policyName; }

    public String getPolicyDetails() { return policyDetails; }
    public void setPolicyDetails(String policyDetails) { this.policyDetails = policyDetails; }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long id;
        private String consumerId;
        private String invoiceType;
        private BigDecimal totalAmount;
        private BigDecimal finalAmount;
        private BigDecimal consumptionKwh;
        private String profile;
        private String bandeira;
        private Integer outliers;
        private LocalDateTime generatedAt;
        private InvoiceStatus status;
        private String policyName;
        private String policyDetails;

        public Builder id(Long id) { this.id = id; return this; }
        public Builder consumerId(String consumerId) { this.consumerId = consumerId; return this; }
        public Builder invoiceType(String invoiceType) { this.invoiceType = invoiceType; return this; }
        public Builder totalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; return this; }
        public Builder finalAmount(BigDecimal finalAmount) { this.finalAmount = finalAmount; return this; }
        public Builder consumptionKwh(BigDecimal consumptionKwh) { this.consumptionKwh = consumptionKwh; return this; }
        public Builder profile(String profile) { this.profile = profile; return this; }
        public Builder bandeira(String bandeira) { this.bandeira = bandeira; return this; }
        public Builder outliers(Integer outliers) { this.outliers = outliers; return this; }
        public Builder generatedAt(LocalDateTime generatedAt) { this.generatedAt = generatedAt; return this; }
        public Builder status(InvoiceStatus status) { this.status = status; return this; }
        public Builder policyName(String policyName) { this.policyName = policyName; return this; }
        public Builder policyDetails(String policyDetails) { this.policyDetails = policyDetails; return this; }

        public InvoiceResponseDTO build() {
            return new InvoiceResponseDTO(id, consumerId, invoiceType, totalAmount, finalAmount,
                    consumptionKwh, profile, bandeira, outliers, generatedAt, status, policyName, policyDetails);
        }
    }
}


