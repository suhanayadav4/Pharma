package com.pharmaguard.pharmacy;

import com.pharmaguard.common.api.ApiResponse;
import com.pharmaguard.pharmacy.dto.PharmacyRegisterRequest;
import com.pharmaguard.pharmacy.dto.PharmacyResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/pharmacies")
@Tag(name = "Pharmacy Multi-Tenancy", description = "Endpoints for independent pharmacy registration, discovery, and tenant profiles")
public class PharmacyController {

    private final PharmacyService pharmacyService;

    public PharmacyController(PharmacyService pharmacyService) {
        this.pharmacyService = pharmacyService;
    }

    @PostMapping
    @Operation(summary = "Register a new pharmacy organization", description = "Registers an independent pharmacy tenant with drug license details")
    public ResponseEntity<ApiResponse<PharmacyResponse>> registerPharmacy(@Valid @RequestBody PharmacyRegisterRequest request) {
        PharmacyResponse response = pharmacyService.registerPharmacy(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Pharmacy registered successfully", response));
    }

    @GetMapping("/current")
    @Operation(summary = "Get current authenticated pharmacy", description = "Retrieves tenant organization details for the active session")
    public ResponseEntity<ApiResponse<PharmacyResponse>> getCurrentPharmacy() {
        PharmacyResponse response = pharmacyService.getCurrentPharmacy();
        return ResponseEntity.ok(ApiResponse.success("Current pharmacy retrieved", response));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get pharmacy by ID", description = "Retrieves public organization details for a specific pharmacy")
    public ResponseEntity<ApiResponse<PharmacyResponse>> getPharmacyById(@PathVariable UUID id) {
        PharmacyResponse response = pharmacyService.getPharmacyById(id);
        return ResponseEntity.ok(ApiResponse.success("Pharmacy retrieved", response));
    }

    @GetMapping
    @PreAuthorize("hasRole('ROLE_SYSTEM_ADMIN')")
    @Operation(summary = "List all pharmacies", description = "Platform administrator endpoint to audit all registered pharmacy tenants")
    public ResponseEntity<ApiResponse<List<PharmacyResponse>>> getAllPharmacies() {
        List<PharmacyResponse> pharmacies = pharmacyService.getAllPharmacies();
        return ResponseEntity.ok(ApiResponse.success("Pharmacies retrieved", pharmacies));
    }
}
