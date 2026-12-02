package com.petcare.insurancebillingservice.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "claims")
public class Claim {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "pet_id", nullable = false)
    private Long petId;

    @Column(name = "owner_tax_number", nullable = false)
    private String ownerTaxNumber; // ΑΦΜ Ιδιοκτήτη

    @Column(name = "claim_type", nullable = false)
    private String claimType; // π.χ. "VACCINATION", "SURGERY", "CHECKUP"

    @Column(nullable = false)
    private BigDecimal amount;

    @Column(nullable = false)
    private String status; // π.χ. "PENDING", "APPROVED", "REJECTED"

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    // Default Constructor (Απαραίτητος για το JPA/Hibernate)
    public Claim() {
    }

    // Constructor με πεδία
    public Claim(Long petId, String ownerTaxNumber, String claimType, BigDecimal amount, String status) {
        this.petId = petId;
        this.ownerTaxNumber = ownerTaxNumber;
        this.claimType = claimType;
        this.amount = amount;
        this.status = status;
        this.createdAt = LocalDateTime.now();
    }

    @PrePersist
    protected void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
    }

    // --- Getters and Setters ---

    public Long getId() {
        return id;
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


}