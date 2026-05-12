package br.com.smartgrid.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO para receber payload do Elixir.
 */
public class InvoiceDTO {

    @JsonProperty("consumerId")
    private String consumerId;

    @JsonProperty("totalAmount")
    private BigDecimal totalAmount;

    @JsonProperty("consumptionKwh")
    private BigDecimal consumptionKwh;

    @JsonProperty("profile")
    private String profile;

    @JsonProperty("bandeira")
    private String bandeira;

    @JsonProperty("outliers")
    private Integer outliers;

    @JsonProperty("generatedAt")
    private LocalDateTime generatedAt;

    // Construtores
    public InvoiceDTO() {
    }

    public InvoiceDTO(String consumerId, BigDecimal totalAmount, BigDecimal consumptionKwh,
                      String profile, String bandeira, Integer outliers, LocalDateTime generatedAt) {
        this.consumerId = consumerId;
        this.totalAmount = totalAmount;
        this.consumptionKwh = consumptionKwh;
        this.profile = profile;
        this.bandeira = bandeira;
        this.outliers = outliers;
        this.generatedAt = generatedAt;
    }

    // Getters e Setters
    public String getConsumerId() {
        return consumerId;
    }

    public void setConsumerId(String consumerId) {
        this.consumerId = consumerId;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public BigDecimal getConsumptionKwh() {
        return consumptionKwh;
    }

    public void setConsumptionKwh(BigDecimal consumptionKwh) {
        this.consumptionKwh = consumptionKwh;
    }

    public String getProfile() {
        return profile;
    }

    public void setProfile(String profile) {
        this.profile = profile;
    }

    public String getBandeira() {
        return bandeira;
    }

    public void setBandeira(String bandeira) {
        this.bandeira = bandeira;
    }

    public Integer getOutliers() {
        return outliers;
    }

    public void setOutliers(Integer outliers) {
        this.outliers = outliers;
    }

    public LocalDateTime getGeneratedAt() {
        return generatedAt;
    }

    public void setGeneratedAt(LocalDateTime generatedAt) {
        this.generatedAt = generatedAt;
    }

    // Builder pattern
    public static InvoiceDTOBuilder builder() {
        return new InvoiceDTOBuilder();
    }

    public InvoiceDTOBuilder toBuilder() {
        return new InvoiceDTOBuilder()
            .consumerId(this.consumerId)
            .totalAmount(this.totalAmount)
            .consumptionKwh(this.consumptionKwh)
            .profile(this.profile)
            .bandeira(this.bandeira)
            .outliers(this.outliers)
            .generatedAt(this.generatedAt);
    }

    // Static Inner Builder Class
    public static class InvoiceDTOBuilder {
        private String consumerId;
        private BigDecimal totalAmount;
        private BigDecimal consumptionKwh;
        private String profile;
        private String bandeira;
        private Integer outliers;
        private LocalDateTime generatedAt;

        public InvoiceDTOBuilder consumerId(String consumerId) {
            this.consumerId = consumerId;
            return this;
        }

        public InvoiceDTOBuilder totalAmount(BigDecimal totalAmount) {
            this.totalAmount = totalAmount;
            return this;
        }

        public InvoiceDTOBuilder consumptionKwh(BigDecimal consumptionKwh) {
            this.consumptionKwh = consumptionKwh;
            return this;
        }

        public InvoiceDTOBuilder profile(String profile) {
            this.profile = profile;
            return this;
        }

        public InvoiceDTOBuilder bandeira(String bandeira) {
            this.bandeira = bandeira;
            return this;
        }

        public InvoiceDTOBuilder outliers(Integer outliers) {
            this.outliers = outliers;
            return this;
        }

        public InvoiceDTOBuilder generatedAt(LocalDateTime generatedAt) {
            this.generatedAt = generatedAt;
            return this;
        }

        public InvoiceDTO build() {
            InvoiceDTO dto = new InvoiceDTO();
            dto.consumerId = this.consumerId;
            dto.totalAmount = this.totalAmount;
            dto.consumptionKwh = this.consumptionKwh;
            dto.profile = this.profile;
            dto.bandeira = this.bandeira;
            dto.outliers = this.outliers;
            dto.generatedAt = this.generatedAt;
            return dto;
        }
    }
}


