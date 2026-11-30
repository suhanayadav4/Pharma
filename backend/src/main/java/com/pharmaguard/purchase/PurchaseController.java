package com.pharmaguard.purchase;

import com.pharmaguard.common.api.ApiResponse;
import com.pharmaguard.purchase.dto.PurchaseRequest;
import com.pharmaguard.purchase.dto.PurchaseResponse;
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
@RequestMapping("/api/v1/purchases")
@Tag(name = "Purchase Invoices & Intake", description = "Endpoints for vendor purchase invoice recording and automated inventory stock-in")
public class PurchaseController {

    private final PurchaseService purchaseService;

    public PurchaseController(PurchaseService purchaseService) {
        this.purchaseService = purchaseService;
    }

    @PostMapping
    @Operation(summary = "Record purchase invoice", description = "Records a vendor invoice, auto-creates/updates inventory batches, and logs ledger movements")
    public ResponseEntity<ApiResponse<PurchaseResponse>> createPurchase(
            @Valid @RequestBody PurchaseRequest request,
            Authentication authentication) {
        PurchaseResponse response = purchaseService.createPurchase(request, authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Purchase invoice recorded successfully", response));
    }

    @GetMapping
    @Operation(summary = "List all purchases", description = "Returns purchase invoice history for the current pharmacy tenant")
    public ResponseEntity<ApiResponse<List<PurchaseResponse>>> getPurchases() {
        List<PurchaseResponse> purchases = purchaseService.getPurchases();
        return ResponseEntity.ok(ApiResponse.success("Purchases retrieved", purchases));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get purchase by ID", description = "Retrieves vendor invoice details and line items")
    public ResponseEntity<ApiResponse<PurchaseResponse>> getPurchaseById(@PathVariable UUID id) {
        PurchaseResponse purchase = purchaseService.getPurchaseById(id);
        return ResponseEntity.ok(ApiResponse.success("Purchase retrieved", purchase));
    }
}
