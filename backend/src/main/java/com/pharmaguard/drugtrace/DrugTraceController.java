package com.pharmaguard.drugtrace;

import com.pharmaguard.common.api.ApiResponse;
import com.pharmaguard.drugtrace.dto.NoticeRequest;
import com.pharmaguard.drugtrace.dto.NoticeResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/drugtrace")
@Tag(name = "DrugTrace — Recall & Batch Quarantine", description = "Endpoints for ingesting regulatory notices, batch matching, and instant sales blocking")
public class DrugTraceController {

    private final DrugTraceService drugTraceService;

    public DrugTraceController(DrugTraceService drugTraceService) {
        this.drugTraceService = drugTraceService;
    }

    @PostMapping("/notices")
    @PreAuthorize("hasAnyRole('ROLE_PHARMACIST', 'ROLE_PHARMACY_ADMIN', 'ROLE_SYSTEM_ADMIN')")
    @Operation(summary = "Ingest regulatory recall notice", description = "Uploads a recall notice, scans pharmacy inventory, auto-quarantines affected batches, and hard-blocks them from sale")
    public ResponseEntity<ApiResponse<NoticeResponse>> createNotice(
            @Valid @RequestBody NoticeRequest request,
            Authentication authentication) {
        NoticeResponse response = drugTraceService.processNotice(request, authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Regulatory notice processed and matching batches quarantined", response));
    }

    @GetMapping("/notices")
    @Operation(summary = "List all regulatory notices", description = "Returns active recall circulars issued by regulatory authorities")
    public ResponseEntity<ApiResponse<List<NoticeResponse>>> getAllNotices() {
        List<NoticeResponse> notices = drugTraceService.getAllNotices();
        return ResponseEntity.ok(ApiResponse.success("Notices retrieved", notices));
    }

    @GetMapping("/recalled-batches")
    @Operation(summary = "List recalled batches in pharmacy", description = "Returns inventory batches that are currently quarantined and blocked under recall orders")
    public ResponseEntity<ApiResponse<List<RecalledBatch>>> getRecalledBatches() {
        List<RecalledBatch> recalled = drugTraceService.getRecalledBatchesForPharmacy();
        return ResponseEntity.ok(ApiResponse.success("Recalled batches retrieved", recalled));
    }
}
