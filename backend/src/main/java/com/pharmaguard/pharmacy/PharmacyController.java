package com.pharmaguard.pharmacy;

import com.pharmaguard.admin.AdminPharmacyResponse;
import com.pharmaguard.admin.SystemAdminService;
import com.pharmaguard.common.api.ApiResponse;
import com.pharmaguard.pharmacy.dto.PharmacyRegisterRequest;
import com.pharmaguard.pharmacy.dto.DirectorySettingsRequest;
import com.pharmaguard.pharmacy.dto.PharmacyDirectoryResponse;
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
    private final SystemAdminService systemAdminService;

    public PharmacyController(PharmacyService pharmacyService, SystemAdminService systemAdminService) {
        this.pharmacyService = pharmacyService;
        this.systemAdminService = systemAdminService;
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
    public ResponseEntity<ApiResponse<PharmacyDirectoryResponse>> getPharmacyById(@PathVariable UUID id) {
        PharmacyDirectoryResponse response = pharmacyService.getPublicPharmacyById(id);
        return ResponseEntity.ok(ApiResponse.success("Pharmacy retrieved", response));
    }

    @GetMapping
    @PreAuthorize("hasAuthority('ROLE_SYSTEM_ADMIN')")
    @Operation(summary = "List all pharmacies", description = "Platform administrator endpoint to audit all registered pharmacy tenants")
    public ResponseEntity<ApiResponse<List<AdminPharmacyResponse>>> getAllPharmacies() {
        List<AdminPharmacyResponse> pharmacies = systemAdminService.getPharmacies();
        return ResponseEntity.ok(ApiResponse.success("Pharmacies retrieved", pharmacies));
    }

    @PutMapping("/current/directory")
    @PreAuthorize("hasAuthority('ROLE_PHARMACY_ADMIN')")
    @Operation(summary = "Update public pharmacy directory settings", description = "Controls opt-in location, opening hours, website, and online delivery details")
    public ResponseEntity<ApiResponse<PharmacyResponse>> updateDirectorySettings(
            @Valid @RequestBody DirectorySettingsRequest request) {
        PharmacyResponse response = pharmacyService.updateDirectorySettings(request);
        return ResponseEntity.ok(ApiResponse.success("Pharmacy directory settings updated", response));
    }

    @GetMapping("/directory")
    @Operation(summary = "Find opted-in nearby pharmacies", description = "Returns only public directory listings; no customer, pricing, or stock quantity data is exposed")
    public ResponseEntity<ApiResponse<List<PharmacyDirectoryResponse>>> getDirectory(
            @RequestParam(required = false) Double latitude,
            @RequestParam(required = false) Double longitude,
            @RequestParam(defaultValue = "10") double radiusKm) {
        return ResponseEntity.ok(ApiResponse.success(
                "Pharmacy directory retrieved",
                pharmacyService.getDirectory(latitude, longitude, radiusKm, null)));
    }

    @GetMapping("/directory/availability")
    @Operation(summary = "Check medicine availability at opted-in pharmacies", description = "Returns only availability status for active, unexpired batches at directory-listed pharmacies")
    public ResponseEntity<ApiResponse<List<PharmacyDirectoryResponse>>> getMedicineAvailability(
            @RequestParam UUID medicineId,
            @RequestParam(required = false) Double latitude,
            @RequestParam(required = false) Double longitude,
            @RequestParam(defaultValue = "10") double radiusKm) {
        return ResponseEntity.ok(ApiResponse.success(
                "Pharmacy availability retrieved",
                pharmacyService.getAvailability(latitude, longitude, radiusKm, medicineId)));
    }
}
