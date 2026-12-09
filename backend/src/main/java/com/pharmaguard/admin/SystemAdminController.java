package com.pharmaguard.admin;

import com.pharmaguard.auth.UserPrincipal;
import com.pharmaguard.auth.LicenseDocumentStorageService;
import com.pharmaguard.common.api.ApiResponse;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin")
@PreAuthorize("hasAuthority('ROLE_SYSTEM_ADMIN')")
public class SystemAdminController {

    private final SystemAdminService adminService;

    public SystemAdminController(SystemAdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/overview")
    public ResponseEntity<ApiResponse<AdminOverviewResponse>> getOverview() {
        return ResponseEntity.ok(ApiResponse.success("Privacy-preserving platform overview retrieved", adminService.getOverview()));
    }

    @GetMapping("/pharmacies")
    public ResponseEntity<ApiResponse<List<AdminPharmacyResponse>>> getPharmacies() {
        return ResponseEntity.ok(ApiResponse.success("Pharmacy operational summaries retrieved", adminService.getPharmacies()));
    }

    @GetMapping("/users")
    public ResponseEntity<ApiResponse<List<AdminUserResponse>>> getUsers() {
        return ResponseEntity.ok(ApiResponse.success("Platform user records retrieved", adminService.getUsers()));
    }

    @GetMapping("/users/{userId}/license-document")
    public ResponseEntity<byte[]> getLicenseDocument(@PathVariable UUID userId) {
        LicenseDocumentStorageService.StoredLicenseDocument document = adminService.getLicenseDocument(userId);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(document.contentType()))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename(document.filename()).build().toString())
                .body(document.content());
    }

    @PatchMapping("/pharmacies/{pharmacyId}/status")
    public ResponseEntity<ApiResponse<AdminPharmacyResponse>> updatePharmacyStatus(
            @PathVariable UUID pharmacyId,
            @RequestParam String status,
            Authentication authentication,
            HttpServletRequest request) {
        UserPrincipal actor = (UserPrincipal) authentication.getPrincipal();
        return ResponseEntity.ok(ApiResponse.success(
                "Pharmacy status updated",
                adminService.updatePharmacyStatus(pharmacyId, status, actor.getId(), actor.getUsername(), request.getRemoteAddr())));
    }

    @GetMapping("/manufacturer-applications")
    public ResponseEntity<ApiResponse<List<ManufacturerApplicationResponse>>> getManufacturerApplications() {
        return ResponseEntity.ok(ApiResponse.success(
                "Pending manufacturer applications retrieved",
                adminService.getManufacturerApplications()));
    }

    @PostMapping("/manufacturer-applications/{userId}/review")
    public ResponseEntity<ApiResponse<ManufacturerApplicationResponse>> reviewManufacturerApplication(
            @PathVariable UUID userId,
            @RequestParam boolean approve,
            Authentication authentication,
            HttpServletRequest request) {
        UserPrincipal actor = (UserPrincipal) authentication.getPrincipal();
        ManufacturerApplicationResponse response = adminService.reviewManufacturerApplication(
                userId, approve, actor.getId(), actor.getUsername(), request.getRemoteAddr());
        return ResponseEntity.ok(ApiResponse.success(
                approve ? "Manufacturer application approved" : "Manufacturer application rejected",
                response));
    }

    @GetMapping("/pharmacist-applications")
    public ResponseEntity<ApiResponse<List<PharmacistApplicationResponse>>> getPharmacistApplications() {
        return ResponseEntity.ok(ApiResponse.success(
                "Pending pharmacist applications retrieved", adminService.getPharmacistApplications()));
    }

    @PostMapping("/pharmacist-applications/{userId}/review")
    public ResponseEntity<ApiResponse<PharmacistApplicationResponse>> reviewPharmacistApplication(
            @PathVariable UUID userId,
            @RequestParam boolean approve,
            Authentication authentication,
            HttpServletRequest request) {
        UserPrincipal actor = (UserPrincipal) authentication.getPrincipal();
        PharmacistApplicationResponse response = adminService.reviewPharmacistApplication(
                userId, approve, actor.getId(), actor.getUsername(), request.getRemoteAddr());
        return ResponseEntity.ok(ApiResponse.success(
                approve ? "Pharmacist application approved" : "Pharmacist application rejected",
                response));
    }

    @PostMapping("/accounts")
    public ResponseEntity<ApiResponse<AdminAccountResponse>> createSystemAdmin(
            @Valid @RequestBody AdminAccountRequest accountRequest,
            Authentication authentication,
            HttpServletRequest request) {
        UserPrincipal actor = (UserPrincipal) authentication.getPrincipal();
        AdminAccountResponse response = adminService.createSystemAdmin(
                accountRequest, actor.getId(), actor.getUsername(), request.getRemoteAddr());
        return ResponseEntity.status(org.springframework.http.HttpStatus.CREATED)
                .body(ApiResponse.created("System administrator account created", response));
    }
}
