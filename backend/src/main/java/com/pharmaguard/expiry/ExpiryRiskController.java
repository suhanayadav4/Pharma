package com.pharmaguard.expiry;

import com.pharmaguard.common.api.ApiResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/expiry")
@PreAuthorize("hasAnyAuthority('ROLE_PHARMACY_ADMIN', 'ROLE_PHARMACIST', 'ROLE_STAFF', 'ROLE_AUDITOR')")
public class ExpiryRiskController {

    private final ExpiryRiskService service;

    public ExpiryRiskController(ExpiryRiskService service) {
        this.service = service;
    }

    /**
     * GET /api/v1/expiry/alerts?withinDays=90
     * Returns all near-expiry batches with tier (CRITICAL/HIGH/MEDIUM) and financial exposure.
     */
    @GetMapping("/alerts")
    public ResponseEntity<ApiResponse<List<ExpiryRiskService.ExpiryAlert>>> getAlerts(
            @RequestParam(defaultValue = "90") int withinDays) {
        return ResponseEntity.ok(ApiResponse.success(service.getExpiryAlerts(withinDays)));
    }

    /**
     * GET /api/v1/expiry/financial-exposure?withinDays=90
     * Returns summary of financial exposure from near-expiry stock.
     */
    @GetMapping("/financial-exposure")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getExposure(
            @RequestParam(defaultValue = "90") int withinDays) {
        return ResponseEntity.ok(ApiResponse.success(service.getFinancialExposureSummary(withinDays)));
    }
}
