package com.petcare.insurancebillingservice.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class InsuranceAndBillingClaimResponse {

    private Long id;
    private Long petId;
    private String ownerTaxNumber;
    private String claimType;
    private BigDecimal amount;
    private String status;
    private LocalDateTime createdAt;

    public InsuranceAndBillingClaimResponse() {}

    public InsuranceAndBillingClaimResponse(Long id, Long petId, String ownerTaxNumber, String claimType, BigDecimal amount, String status, LocalDateTime createdAt) {
        this.id = id;
        this.petId = petId;
        this.ownerTaxNumber = ownerTaxNumber;
        this.claimType = claimType;
        this.amount = amount;
        this.status = status;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getPetId() {
        return petId;
    }

    public void setPetId(Long petId) {
        this.petId = petId;
    }

    public String getOwnerTaxNumber() {
        return ownerTaxNumber;
    }

    public void setOwnerTaxNumber(String ownerTaxNumber) {
        this.ownerTaxNumber = ownerTaxNumber;
    }

    public String getClaimType() {
        return claimType;
    }

    public void setClaimType(String claimType) {
        this.claimType = claimType;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;

    }

}