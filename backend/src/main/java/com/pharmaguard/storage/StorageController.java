package com.pharmaguard.storage;

import com.pharmaguard.common.api.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/storage")
public class StorageController {

    private final StorageMonitoringService service;

    public StorageController(StorageMonitoringService service) {
        this.service = service;
    }

    @PostMapping("/temperature-logs")
    public ResponseEntity<ApiResponse<TemperatureLog>> logTemperature(
            @RequestParam String location,
            @RequestParam BigDecimal temperatureCelsius,
            @RequestParam(required = false) BigDecimal minThreshold,
            @RequestParam(required = false) BigDecimal maxThreshold,
            @RequestParam(required = false) String loggedBy,
            @RequestParam(required = false) String notes) {
        return ResponseEntity.ok(ApiResponse.success(
                service.logTemperature(location, temperatureCelsius, minThreshold, maxThreshold, loggedBy, notes)));
    }

    @GetMapping("/temperature-logs")
    public ResponseEntity<ApiResponse<List<TemperatureLog>>> getLogs() {
        return ResponseEntity.ok(ApiResponse.success(service.getTemperatureLogs()));
    }

    @GetMapping("/temperature-logs/excursions")
    public ResponseEntity<ApiResponse<List<TemperatureLog>>> getExcursions() {
        return ResponseEntity.ok(ApiResponse.success(service.getExcursions()));
    }

    @GetMapping("/incidents/open")
    public ResponseEntity<ApiResponse<List<StorageIncident>>> getOpenIncidents() {
        return ResponseEntity.ok(ApiResponse.success(service.getOpenIncidents()));
    }

    @PatchMapping("/incidents/{incidentId}/resolve")
    public ResponseEntity<ApiResponse<StorageIncident>> resolveIncident(
            @PathVariable UUID incidentId,
            @RequestParam String correctiveAction,
            @RequestParam(required = false) String resolvedBy) {
        return ResponseEntity.ok(ApiResponse.success(service.resolveIncident(incidentId, correctiveAction, resolvedBy)));
    }
}
