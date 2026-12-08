package com.petcare.insurancebillingservice.service;

import com.petcare.insurancebillingservice.dto.InsuranceAndBillingClaimRequest;
import com.petcare.insurancebillingservice.dto.InsuranceAndBillingClaimResponse;
import com.petcare.insurancebillingservice.model.Claim;
import com.petcare.insurancebillingservice.repository.ClaimRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class ClaimService {

    private final ClaimRepository claimRepository;

    public ClaimService(ClaimRepository claimRepository) {
        this.claimRepository = claimRepository;
    }

    // 1. Create a new insurance claim
    public InsuranceAndBillingClaimResponse createClaim(InsuranceAndBillingClaimRequest request) {
        String type = request.getClaimType().trim().toUpperCase();

        // Validation of the claim type. It must be one of the 3 allowed values
        if (!type.equals("VACCINATION") && !type.equals("SURGERY") && !type.equals("CHECKUP")) {
            throw new IllegalArgumentException(
                    "Invalid claim type: " + request.getClaimType() +
                            ". Allowed values: VACCINATION, SURGERY, CHECKUP"
            );
        }

        Claim claim = new Claim();
        claim.setPetId(request.getPetId());
        claim.setOwnerTaxNumber(request.getOwnerTaxNumber().trim());
        claim.setClaimType(type);
        claim.setAmount(request.getAmount());
        claim.setStatus("PENDING");

        Claim savedClaim = claimRepository.save(claim);
        return mapToResponse(savedClaim);
    }

    // 2. Retrieve all claims
    public List<InsuranceAndBillingClaimResponse> getAllClaims() {
        List<Claim> claimsFromDb = claimRepository.findAll();
        List<InsuranceAndBillingClaimResponse> responseList = new ArrayList<>();

        for (Claim claim : claimsFromDb) {
            responseList.add(mapToResponse(claim));
        }

        return responseList;
    }

    // 3. Retrieve a single claim by ID
    public InsuranceAndBillingClaimResponse getClaimById(Long id) {
        Optional<Claim> optionalClaim = claimRepository.findById(id);

        if (optionalClaim.isEmpty()){

            throw new RuntimeException("Claim not found with ID: " + id);
        }
        Claim claim =optionalClaim.get();
        return mapToResponse(claim);
    }

    // 4. Retrieve all claims for a specific pet
    public List<InsuranceAndBillingClaimResponse> getClaimsByPetId(Long petId) {
        List<Claim> claimsFromDb =  claimRepository.findByPetId(petId);
        List<InsuranceAndBillingClaimResponse> responseList = new ArrayList<>();

        for (Claim claim : claimsFromDb) {
            responseList.add(mapToResponse(claim));

        }
        return responseList;
    }

    // Mapper: Convert Entity (Claim) -> Response DTO (B2c)
    private InsuranceAndBillingClaimResponse mapToResponse(Claim claim) {
        return new InsuranceAndBillingClaimResponse(
                claim.getId(),
                claim.getPetId(),
                claim.getOwnerTaxNumber(),
                claim.getClaimType(),
                claim.getAmount(),
                claim.getStatus(),
                claim.getCreatedAt()
        );
    }
}