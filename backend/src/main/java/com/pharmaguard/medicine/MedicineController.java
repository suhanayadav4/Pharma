package com.pharmaguard.medicine;

import com.pharmaguard.common.api.ApiResponse;
import com.pharmaguard.medicine.dto.MedicineRequest;
import com.pharmaguard.medicine.dto.MedicineResponse;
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
@RequestMapping("/api/v1/medicines")
@Tag(name = "Master Medicine Catalogue", description = "Endpoints for medicine master catalogue management and regulatory classifications")
public class MedicineController {

    private final MedicineService medicineService;

    public MedicineController(MedicineService medicineService) {
        this.medicineService = medicineService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ROLE_PHARMACIST', 'ROLE_PHARMACY_ADMIN', 'ROLE_SYSTEM_ADMIN')")
    @Operation(summary = "Create medicine in catalogue", description = "Adds a validated medicine with brand name, generic formulation, strength, and regulatory schedule")
    public ResponseEntity<ApiResponse<MedicineResponse>> createMedicine(@Valid @RequestBody MedicineRequest request) {
        MedicineResponse response = medicineService.createMedicine(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Medicine registered successfully", response));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get medicine by ID", description = "Retrieves master medicine record and regulatory classification")
    public ResponseEntity<ApiResponse<MedicineResponse>> getMedicineById(@PathVariable UUID id) {
        MedicineResponse response = medicineService.getMedicineById(id);
        return ResponseEntity.ok(ApiResponse.success("Medicine retrieved", response));
    }

    @GetMapping
    @Operation(summary = "List all medicines", description = "Returns active medicines in the master catalogue")
    public ResponseEntity<ApiResponse<List<MedicineResponse>>> getAllMedicines() {
        List<MedicineResponse> medicines = medicineService.getAllMedicines();
        return ResponseEntity.ok(ApiResponse.success("Medicines retrieved", medicines));
    }

    @GetMapping("/search")
    @Operation(summary = "Search medicines", description = "Searches medicines by brand or generic name substring")
    public ResponseEntity<ApiResponse<List<MedicineResponse>>> searchMedicines(@RequestParam String q) {
        List<MedicineResponse> results = medicineService.searchMedicines(q);
        return ResponseEntity.ok(ApiResponse.success("Search results retrieved", results));
    }

    @GetMapping("/schedule/{schedule}")
    @Operation(summary = "Filter by regulatory schedule", description = "Returns medicines matching a regulatory schedule (e.g., SCHEDULE_H, SCHEDULE_H1, OTC)")
    public ResponseEntity<ApiResponse<List<MedicineResponse>>> getBySchedule(@PathVariable RegulatorySchedule schedule) {
        List<MedicineResponse> results = medicineService.getMedicinesBySchedule(schedule);
        return ResponseEntity.ok(ApiResponse.success("Scheduled medicines retrieved", results));
    }
}
