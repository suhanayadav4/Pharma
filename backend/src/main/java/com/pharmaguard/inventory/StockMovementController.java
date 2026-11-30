package com.pharmaguard.inventory;

import com.pharmaguard.common.api.ApiResponse;
import com.pharmaguard.inventory.dto.StockMovementResponse;
import com.pharmaguard.pharmacy.PharmacyContextHolder;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/inventory/movements")
@Tag(name = "Stock Movement Ledger", description = "Endpoints for immutable stock movement audit trail and transaction logs")
public class StockMovementController {

    private final StockMovementLedgerService ledgerService;

    public StockMovementController(StockMovementLedgerService ledgerService) {
        this.ledgerService = ledgerService;
    }

    @GetMapping
    @Operation(summary = "Get pharmacy stock movements", description = "Returns chronological stock movements (intake, deduction, adjustments, returns) for the active pharmacy")
    public ResponseEntity<ApiResponse<List<StockMovementResponse>>> getPharmacyMovements() {
        UUID pharmacyId = PharmacyContextHolder.getRequiredPharmacyId();
        List<StockMovementResponse> movements = ledgerService.getMovementsByPharmacy(pharmacyId);
        return ResponseEntity.ok(ApiResponse.success("Stock movements retrieved", movements));
    }

    @GetMapping("/batch/{batchId}")
    @Operation(summary = "Get movements for batch", description = "Returns the complete lifecycle ledger for a specific batch number")
    public ResponseEntity<ApiResponse<List<StockMovementResponse>>> getBatchMovements(@PathVariable UUID batchId) {
        List<StockMovementResponse> movements = ledgerService.getMovementsByBatch(batchId);
        return ResponseEntity.ok(ApiResponse.success("Batch movements retrieved", movements));
    }
}
