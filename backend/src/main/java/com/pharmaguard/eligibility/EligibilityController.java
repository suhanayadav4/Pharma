package com.pharmaguard.eligibility;

import com.pharmaguard.common.api.ApiResponse;
import com.pharmaguard.eligibility.dto.EligibilityCheckRequest;
import com.pharmaguard.eligibility.dto.EligibilityResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/eligibility")
@Tag(name = "Sales Eligibility Engine", description = "Backend safety engine preventing sale of recalled, expired, or unverified prescription batches")
public class EligibilityController {

    private final SalesEligibilityEngine eligibilityEngine;

    public EligibilityController(SalesEligibilityEngine eligibilityEngine) {
        this.eligibilityEngine = eligibilityEngine;
    }

    @PostMapping("/check")
    @Operation(summary = "Validate sale eligibility", description = "Runs pre-sale safety validations against recall lists, expiry dates, and prescription compliance rules")
    public ResponseEntity<ApiResponse<EligibilityResult>> checkEligibility(@Valid @RequestBody EligibilityCheckRequest request) {
        EligibilityResult result = eligibilityEngine.validateSaleEligibility(request);
        return ResponseEntity.ok(ApiResponse.success("Batch is eligible for dispensing", result));
    }
}
