package com.pharmaguard.system;

import com.pharmaguard.common.api.ApiResponse;
import com.pharmaguard.system.dto.HealthResponse;
import com.pharmaguard.system.dto.SystemStatusResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Health check and system diagnostics REST controller.
 */
@RestController
@RequestMapping("/api/v1")
@Tag(name = "System & Health", description = "Endpoints for platform readiness, liveness, and system telemetry")
public class HealthController {

    private final SystemStatusService systemStatusService;

    public HealthController(SystemStatusService systemStatusService) {
        this.systemStatusService = systemStatusService;
    }

    @GetMapping("/health")
    @Operation(summary = "Liveness probe", description = "Returns basic service health status and environment identifier")
    public ResponseEntity<ApiResponse<HealthResponse>> getHealth() {
        HealthResponse health = systemStatusService.getQuickHealth();
        return ResponseEntity.ok(ApiResponse.success("Service is healthy and operating normally", health));
    }

    @GetMapping("/system/status")
    @Operation(summary = "System diagnostics", description = "Returns runtime telemetry including memory stats, uptime, and database connectivity")
    public ResponseEntity<ApiResponse<SystemStatusResponse>> getSystemStatus() {
        SystemStatusResponse status = systemStatusService.getDetailedStatus();
        return ResponseEntity.ok(ApiResponse.success("System diagnostics retrieved successfully", status));
    }
}
