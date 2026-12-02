package com.petcare.insurancebillingservice.controller;

import com.petcare.insurancebillingservice.dto.InsuranceAndBillingClaimRequest;
import com.petcare.insurancebillingservice.dto.InsuranceAndBillingClaimResponse;
import com.petcare.insurancebillingservice.service.ClaimService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/external/insurance")
@Tag(name = "External Insurance & Billing API", description = "Αυτόνομο black-box microservice ασφαλιστικής κάλυψης και αποζημιώσεων (Port 8081)")
public class ClaimController {

    private final ClaimService claimService;

    @Value("${external.insurance.api-key}")
    private String expectedApiKey;

    public ClaimController(ClaimService claimService) {
        this.claimService = claimService;
    }

    // Check Security Header X-API-KEY B7c
    private boolean isAuthorized(String apiKey) {
        return apiKey != null && apiKey.equals(expectedApiKey);
    }

    //Build 401 Unauthorized error response
    private ResponseEntity buildUnauthorizedResponse() {
        Map errorBody = new HashMap();
        errorBody.put("timestamp", LocalDateTime.now());
        errorBody.put("status", HttpStatus.UNAUTHORIZED.value());
        errorBody.put("error", "Unauthorized");
        errorBody.put("message", "Λείπει ή είναι άκυρο το header X-API-KEY");
        return new ResponseEntity(errorBody, HttpStatus.UNAUTHORIZED);
    }

    // Stimulate delay or failure for resilience tests (B8a,B8c)
    private ResponseEntity simulateFaultIfRequested(Integer delay, Boolean fail) {
        if (delay != null && delay > 0) {
            try {
                Thread.sleep(delay);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        // Fake fail
        if (Boolean.TRUE.equals(fail)) {
            Map faultBody = new HashMap();
            faultBody.put("timestamp", LocalDateTime.now());
            faultBody.put("status", HttpStatus.INTERNAL_SERVER_ERROR.value());
            faultBody.put("error", "Internal Server Error");
            faultBody.put("message", "Simulated external insurance service outage");
            return new ResponseEntity(faultBody, HttpStatus.INTERNAL_SERVER_ERROR);
        }
        return null;
    }

    // Check pet insurance coverage and claims history
    @GetMapping("/coverage/{petId}")
    @Operation(summary = "Check pet insurance coverage and claims history",
            description = "Returns the insurance plan and previous claims for the specified petId."
    )


    public ResponseEntity getCoverageByPetId(
            @RequestHeader(value = "X-API-KEY", required = false) String apiKey,
            @PathVariable Long petId,
            @RequestParam(required = false) Integer delay,
            @RequestParam(required = false) Boolean fail) {

        if (!isAuthorized(apiKey)) {
            return buildUnauthorizedResponse();
        }

        ResponseEntity faultResponse = simulateFaultIfRequested(delay, fail);
        if (faultResponse != null) {
            return faultResponse;
        }

        List claims = claimService.getClaimsByPetId(petId);
        Map coverageSummary = new HashMap();
        coverageSummary.put("petId", petId);
        coverageSummary.put("insured", true);
        coverageSummary.put("plan", "GOLD_PET_CARE");
        coverageSummary.put("coveragePercentage", 80);
        coverageSummary.put("previousClaimsCount", claims.size());
        coverageSummary.put("claimsHistory", claims);

        return ResponseEntity.ok(coverageSummary);
    }

    @PostMapping("/claims")
    @Operation(
            summary = "Sumbit a new insurance claim (Mutation)",
            description = "Registers a new claim with initial status PENDING.")
    public ResponseEntity createClaim(
            @RequestHeader(value = "X-API-KEY", required = false) String apiKey,
            @Valid @RequestBody InsuranceAndBillingClaimRequest request,
            @RequestParam(required = false) Integer delay,
            @RequestParam(required = false) Boolean fail) {

        if (!isAuthorized(apiKey)) {
            return buildUnauthorizedResponse();
        }

        ResponseEntity faultResponse = simulateFaultIfRequested(delay, fail);
        if (faultResponse != null) {
            return faultResponse;
        }
        InsuranceAndBillingClaimResponse response = claimService.createClaim(request);
        return new ResponseEntity(response, HttpStatus.CREATED);


    }

    // Retrieve all submitted claims
    @GetMapping("/claims")
    @Operation(
            summary = "Get all insurance claims",
            description = "Returns the complete list of submitted insurance claims")

    public ResponseEntity getAllClaims(
            @RequestHeader(value = "X-API-KEY", required = false) String apiKey) {

        if (!isAuthorized(apiKey)) {
            return buildUnauthorizedResponse();
        }

        return ResponseEntity.ok(claimService.getAllClaims());
    }
}