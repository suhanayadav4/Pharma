package com.pharmaguard.network;

import com.pharmaguard.common.api.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/network")
public class NetworkController {

    private final MultiPharmacyNetworkService service;

    public NetworkController(MultiPharmacyNetworkService service) {
        this.service = service;
    }

    // ── Listings ──────────────────────────────────────────────────────────────

    @PostMapping("/listings")
    public ResponseEntity<ApiResponse<NetworkStockListing>> createListing(
            @RequestParam UUID medicineId,
            @RequestParam int quantity,
            @RequestParam(required = false) BigDecimal askingPrice,
            @RequestParam(required = false) String notes) {
        return ResponseEntity.ok(ApiResponse.success(service.createListing(medicineId, quantity, askingPrice, notes)));
    }

    @GetMapping("/listings/search")
    public ResponseEntity<ApiResponse<List<NetworkStockListing>>> searchListings(
            @RequestParam(required = false) UUID medicineId) {
        return ResponseEntity.ok(ApiResponse.success(service.searchListings(medicineId)));
    }

    @GetMapping("/listings/mine")
    public ResponseEntity<ApiResponse<List<NetworkStockListing>>> myListings() {
        return ResponseEntity.ok(ApiResponse.success(service.myListings()));
    }

    @DeleteMapping("/listings/{listingId}")
    public ResponseEntity<ApiResponse<NetworkStockListing>> deactivate(@PathVariable UUID listingId) {
        return ResponseEntity.ok(ApiResponse.success(service.deactivateListing(listingId)));
    }

    // ── Transfers ─────────────────────────────────────────────────────────────

    @PostMapping("/transfers/request")
    public ResponseEntity<ApiResponse<TransferRequest>> requestTransfer(
            @RequestParam UUID sourcePharmacyId,
            @RequestParam UUID medicineId,
            @RequestParam int quantity,
            @RequestParam(required = false) String notes,
            @RequestParam(required = false) String requestedBy) {
        return ResponseEntity.ok(ApiResponse.success(
                service.requestTransfer(sourcePharmacyId, medicineId, quantity, notes, requestedBy)));
    }

    @GetMapping("/transfers/incoming")
    public ResponseEntity<ApiResponse<List<TransferRequest>>> incoming() {
        return ResponseEntity.ok(ApiResponse.success(service.incomingRequests()));
    }

    @GetMapping("/transfers/outgoing")
    public ResponseEntity<ApiResponse<List<TransferRequest>>> outgoing() {
        return ResponseEntity.ok(ApiResponse.success(service.outgoingRequests()));
    }

    @PatchMapping("/transfers/{transferId}/status")
    public ResponseEntity<ApiResponse<TransferRequest>> updateStatus(
            @PathVariable UUID transferId,
            @RequestParam TransferRequest.TransferStatus status,
            @RequestParam(required = false) Integer approvedQuantity,
            @RequestParam(required = false) String notes,
            @RequestParam(required = false) String actionBy) {
        return ResponseEntity.ok(ApiResponse.success(
                service.updateTransferStatus(transferId, status, approvedQuantity, notes, actionBy)));
    }
}
