package com.pharmaguard.inventory;

import com.pharmaguard.common.api.ApiResponse;
import com.pharmaguard.inventory.dto.BatchCreateRequest;
import com.pharmaguard.inventory.dto.BatchResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/inventory/batches")
@Tag(name = "Smart Inventory & Batch Traceability", description = "Endpoints for batch-level inventory tracking, near-expiry alerts, and stock adjustments")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @PostMapping
    @Operation(summary = "Create batch entry", description = "Adds a new batch to inventory with manufacturing/expiry dates and prices")
    public ResponseEntity<ApiResponse<BatchResponse>> createBatch(
            @Valid @RequestBody BatchCreateRequest request,
            Authentication authentication) {
        BatchResponse response = inventoryService.createBatch(request, authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Inventory batch created successfully", response));
    }

    @GetMapping
    @Operation(summary = "List all batches", description = "Returns all batches in the current pharmacy's inventory")
    public ResponseEntity<ApiResponse<List<BatchResponse>>> getAllBatches() {
        List<BatchResponse> batches = inventoryService.getAllBatches();
        return ResponseEntity.ok(ApiResponse.success("Batches retrieved", batches));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get batch by ID", description = "Retrieves complete details, prices, and status for a specific batch")
    public ResponseEntity<ApiResponse<BatchResponse>> getBatchById(@PathVariable UUID id) {
        BatchResponse batch = inventoryService.getBatchById(id);
        return ResponseEntity.ok(ApiResponse.success("Batch retrieved", batch));
    }

    @GetMapping("/medicine/{medicineId}")
    @Operation(summary = "List batches for medicine", description = "Returns all inventory batches belonging to a specific catalogue medicine")
    public ResponseEntity<ApiResponse<List<BatchResponse>>> getBatchesForMedicine(@PathVariable UUID medicineId) {
        List<BatchResponse> batches = inventoryService.getBatchesForMedicine(medicineId);
        return ResponseEntity.ok(ApiResponse.success("Batches for medicine retrieved", batches));
    }

    @GetMapping("/near-expiry")
    @Operation(summary = "Near-expiry alert batches", description = "Returns batches expiring within the specified days threshold (default 60 days)")
    public ResponseEntity<ApiResponse<List<BatchResponse>>> getNearExpiryBatches(@RequestParam(defaultValue = "60") int days) {
        List<BatchResponse> batches = inventoryService.getNearExpiryBatches(days);
        return ResponseEntity.ok(ApiResponse.success("Near-expiry batches retrieved", batches));
    }

    @PostMapping("/{id}/adjust")
    @Operation(summary = "Adjust batch quantity", description = "Authorized adjustment of batch quantity with automatic ledger movement logging")
    public ResponseEntity<ApiResponse<BatchResponse>> adjustStock(
            @PathVariable UUID id,
            @RequestParam int newQuantity,
            @RequestParam(defaultValue = "Manual discrepancy count") String reason,
            Authentication authentication) {
        BatchResponse response = inventoryService.adjustStock(id, newQuantity, reason, authentication.getName());
        return ResponseEntity.ok(ApiResponse.success("Stock quantity adjusted", response));
    }

    @PostMapping("/{id}/quarantine")
    @Operation(summary = "Quarantine batch", description = "Quarantines a batch and sets available quantity to 0, preventing any sales")
    public ResponseEntity<ApiResponse<BatchResponse>> quarantineBatch(
            @PathVariable UUID id,
            @RequestParam(defaultValue = "Suspected defect or temperature excursion") String reason,
            Authentication authentication) {
        BatchResponse response = inventoryService.quarantineBatch(id, reason, authentication.getName());
        return ResponseEntity.ok(ApiResponse.success("Batch quarantined successfully", response));
    }
}
