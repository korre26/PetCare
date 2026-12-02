package com.petcare.insurancebillingservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public class InsuranceAndBillingClaimRequest {

    @NotNull(message = "Pet ID is required")
    private Long petId;

    @NotBlank(message = "Owner tax number is required")
    private String ownerTaxNumber;

    @NotBlank(message = "Claim type is required")
    private String claimType;

    @NotNull(message = "Amount is required")
    @Positive(message = "Amount must be greater than 0")
    private BigDecimal amount;

    public InsuranceAndBillingClaimRequest() {}

    public InsuranceAndBillingClaimRequest(Long petId, String ownerTaxNumber, String claimType, BigDecimal amount) {
        this.petId = petId;
        this.ownerTaxNumber = ownerTaxNumber;
        this.claimType = claimType;
        this.amount = amount;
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
}