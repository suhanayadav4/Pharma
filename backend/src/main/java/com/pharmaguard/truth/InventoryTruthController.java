package com.pharmaguard.truth;

import com.pharmaguard.common.api.ApiResponse;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/inventory-truth")
public class InventoryTruthController {

    private final InventoryTruthService service;

    public InventoryTruthController(InventoryTruthService service) {
        this.service = service;
    }

    // ── Sessions ──────────────────────────────────────────────────────────────

    @PostMapping("/sessions")
    public ResponseEntity<ApiResponse<StockCountSession>> createSession(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate sessionDate,
            @RequestParam(required = false) String notes,
            @RequestParam(required = false) String conductedBy) {
        return ResponseEntity.ok(ApiResponse.success(service.createSession(sessionDate, notes, conductedBy)));
    }

    @GetMapping("/sessions")
    public ResponseEntity<ApiResponse<List<StockCountSession>>> listSessions() {
        return ResponseEntity.ok(ApiResponse.success(service.listSessions()));
    }

    @GetMapping("/sessions/{sessionId}")
    public ResponseEntity<ApiResponse<StockCountSession>> getSession(@PathVariable UUID sessionId) {
        return ResponseEntity.ok(ApiResponse.success(service.getSession(sessionId)));
    }

    @PostMapping("/sessions/{sessionId}/complete")
    public ResponseEntity<ApiResponse<StockCountSession>> completeSession(@PathVariable UUID sessionId) {
        return ResponseEntity.ok(ApiResponse.success(service.completeSession(sessionId)));
    }

    // ── Count Items ───────────────────────────────────────────────────────────

    @PostMapping("/sessions/{sessionId}/items")
    public ResponseEntity<ApiResponse<StockCountItem>> addItem(
            @PathVariable UUID sessionId,
            @RequestParam UUID batchId,
            @RequestParam int expectedQuantity,
            @RequestParam int countedQuantity,
            @RequestParam(required = false) String notes) {
        return ResponseEntity.ok(ApiResponse.success(service.addCountItem(sessionId, batchId, expectedQuantity, countedQuantity, notes)));
    }

    @GetMapping("/sessions/{sessionId}/items")
    public ResponseEntity<ApiResponse<List<StockCountItem>>> getItems(@PathVariable UUID sessionId) {
        return ResponseEntity.ok(ApiResponse.success(service.getSessionItems(sessionId)));
    }

    // ── Discrepancies ─────────────────────────────────────────────────────────

    @GetMapping("/sessions/{sessionId}/discrepancies")
    public ResponseEntity<ApiResponse<List<StockDiscrepancy>>> getDiscrepancies(@PathVariable UUID sessionId) {
        return ResponseEntity.ok(ApiResponse.success(service.getDiscrepancies(sessionId)));
    }

    @GetMapping("/discrepancies/unresolved")
    public ResponseEntity<ApiResponse<List<StockDiscrepancy>>> getUnresolved() {
        return ResponseEntity.ok(ApiResponse.success(service.getUnresolved()));
    }

    @PatchMapping("/discrepancies/{discrepancyId}/resolve")
    public ResponseEntity<ApiResponse<StockDiscrepancy>> resolve(
            @PathVariable UUID discrepancyId,
            @RequestParam String status,
            @RequestParam String resolutionNotes,
            @RequestParam(required = false) String resolvedBy) {
        return ResponseEntity.ok(ApiResponse.success(service.resolveDiscrepancy(discrepancyId, status, resolutionNotes, resolvedBy)));
    }
}
