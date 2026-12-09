package com.pharmaguard.demand;

import com.pharmaguard.common.api.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/demand")
public class DemandController {

    private final DemandAnalyticsService service;

    public DemandController(DemandAnalyticsService service) {
        this.service = service;
    }

    /**
     * GET /api/v1/demand/reorder-point/{medicineId}
     * Calculates reorder point using: ROP = ADD × LeadTime + SafetyStock
     */
    @GetMapping("/reorder-point/{medicineId}")
    public ResponseEntity<ApiResponse<DemandAnalyticsService.ReorderRecommendation>> reorderPoint(
            @PathVariable UUID medicineId,
            @RequestParam(defaultValue = "5") int leadTimeDays,
            @RequestParam(defaultValue = "20") int safetyStock,
            @RequestParam(defaultValue = "30") int analysisWindowDays) {
        return ResponseEntity.ok(ApiResponse.success(
                service.calculateReorderPoint(medicineId, leadTimeDays, safetyStock, analysisWindowDays)));
    }

    /**
     * GET /api/v1/demand/sales-trend/{medicineId}?days=30
     * Returns daily sales quantities for charting.
     */
    @GetMapping("/sales-trend/{medicineId}")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> salesTrend(
            @PathVariable UUID medicineId,
            @RequestParam(defaultValue = "30") int days) {
        return ResponseEntity.ok(ApiResponse.success(service.getSalesTrend(medicineId, days)));
    }
}
