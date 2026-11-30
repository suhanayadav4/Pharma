package com.pharmaguard.identity;

import com.pharmaguard.common.api.ApiResponse;
import com.pharmaguard.identity.dto.ResolutionRequest;
import com.pharmaguard.identity.dto.ResolutionResponse;
import com.pharmaguard.identity.dto.ReviewDecisionRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/identity")
@Tag(name = "Medicine Identity Resolution Engine", description = "Endpoints for fuzzy matching, brand deduplication, and pharmacist human-in-the-loop review")
public class IdentityResolutionController {

    private final IdentityResolutionService resolutionService;

    public IdentityResolutionController(IdentityResolutionService resolutionService) {
        this.resolutionService = resolutionService;
    }

    @PostMapping("/resolve")
    @Operation(summary = "Resolve candidate medicine", description = "Matches candidate text against master catalogue using Levenshtein, Jaro-Winkler, and Soundex scoring")
    public ResponseEntity<ApiResponse<ResolutionResponse>> resolveMedicine(@Valid @RequestBody ResolutionRequest request) {
        ResolutionResponse response = resolutionService.resolveMedicine(request);
        return ResponseEntity.ok(ApiResponse.success("Medicine resolved successfully", response));
    }

    @GetMapping("/review-queue")
    @PreAuthorize("hasAnyRole('ROLE_PHARMACIST', 'ROLE_PHARMACY_ADMIN')")
    @Operation(summary = "Get pending review queue", description = "Retrieves ambiguous matches (60-85% similarity) pending licensed pharmacist verification")
    public ResponseEntity<ApiResponse<List<MedicineReviewItem>>> getReviewQueue() {
        List<MedicineReviewItem> queue = resolutionService.getPendingReviewQueue();
        return ResponseEntity.ok(ApiResponse.success("Review queue retrieved", queue));
    }

    @PostMapping("/review-queue/{id}/decide")
    @PreAuthorize("hasAnyRole('ROLE_PHARMACIST', 'ROLE_PHARMACY_ADMIN')")
    @Operation(summary = "Submit review decision", description = "Pharmacist decision to either merge candidate with existing medicine or reject as new catalogue item")
    public ResponseEntity<ApiResponse<MedicineReviewItem>> decideReview(
            @PathVariable UUID id,
            @Valid @RequestBody ReviewDecisionRequest decision,
            Authentication authentication) {
        MedicineReviewItem item = resolutionService.decideReviewItem(id, decision, authentication.getName());
        return ResponseEntity.ok(ApiResponse.success("Decision recorded successfully", item));
    }
}
