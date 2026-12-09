package com.pharmaguard.prescription;

import com.pharmaguard.auth.UserPrincipal;
import com.pharmaguard.common.api.ApiResponse;
import com.pharmaguard.prescription.dto.PrescriptionRequest;
import com.pharmaguard.prescription.dto.PrescriptionResponse;
import com.pharmaguard.prescription.dto.VerificationRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/rxcheck")
@Tag(name = "RxCheck — Prescription Compliance & H1 Register", description = "Endpoints for prescription verification, Schedule H/H1/X compliance, and statutory registers")
public class RxCheckController {

    private final RxCheckService rxCheckService;

    public RxCheckController(RxCheckService rxCheckService) {
        this.rxCheckService = rxCheckService;
    }

    @PostMapping("/prescriptions")
    @Operation(summary = "Ingest prescription", description = "Registers prescription with prescriber info and prescribed drug list")
    public ResponseEntity<ApiResponse<PrescriptionResponse>> createPrescription(@Valid @RequestBody PrescriptionRequest request) {
        PrescriptionResponse response = rxCheckService.createPrescription(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Prescription registered successfully", response));
    }

    @GetMapping("/prescriptions")
    @Operation(summary = "List all prescriptions", description = "Returns prescription records for the active pharmacy")
    public ResponseEntity<ApiResponse<List<PrescriptionResponse>>> getPrescriptions() {
        List<PrescriptionResponse> prescriptions = rxCheckService.getPrescriptions();
        return ResponseEntity.ok(ApiResponse.success("Prescriptions retrieved", prescriptions));
    }

    @PostMapping("/prescriptions/{id}/verify")
    @PreAuthorize("hasAuthority('ROLE_PHARMACIST')")
    @Operation(summary = "Verify prescription (Pharmacist Approval)", description = "Licensed pharmacist reviews and approves/rejects prescription for scheduled dispensing")
    public ResponseEntity<ApiResponse<PrescriptionResponse>> verifyPrescription(
            @PathVariable UUID id,
            @Valid @RequestBody VerificationRequest request,
            Authentication authentication) {
        UserPrincipal pharmacist = (UserPrincipal) authentication.getPrincipal();
        PrescriptionResponse response = rxCheckService.verifyPrescription(id, request, pharmacist);
        return ResponseEntity.ok(ApiResponse.success("Prescription verification status updated", response));
    }

    @GetMapping("/h1-register")
    @PreAuthorize("hasAnyRole('ROLE_PHARMACIST', 'ROLE_PHARMACY_ADMIN', 'ROLE_AUDITOR')")
    @Operation(summary = "Schedule H1 Dispensing Register", description = "Returns statutory Schedule H1 dispensing logs required by regulatory compliance")
    public ResponseEntity<ApiResponse<List<H1DispensingRecord>>> getH1Register() {
        List<H1DispensingRecord> records = rxCheckService.getH1RegisterEntries();
        return ResponseEntity.ok(ApiResponse.success("Schedule H1 register records retrieved", records));
    }
}
