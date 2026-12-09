package com.pharmaguard.copilot;

import com.pharmaguard.common.api.ApiResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/copilot")
@PreAuthorize("hasAnyAuthority('ROLE_PHARMACY_ADMIN', 'ROLE_PHARMACIST', 'ROLE_STAFF')")
public class AiCopilotController {

    private final AiCopilotService service;

    public AiCopilotController(AiCopilotService service) {
        this.service = service;
    }

    /**
     * POST /api/v1/copilot/query
     * Ask PharmaGuard AI a natural language question about pharmacy operations.
     *
     * Example queries:
     * - "Which medicines will expire in the next 30 days?"
     * - "How much money is tied up in near-expiry stock?"
     * - "Are there unresolved inventory discrepancies?"
     * - "Which batches have been recalled?"
     */
    @PostMapping("/query")
    public ResponseEntity<ApiResponse<AiCopilotService.CopilotResponse>> query(
            @RequestBody Map<String, String> body,
            Authentication authentication) {
        String question = body.getOrDefault("question", "");
        return ResponseEntity.ok(ApiResponse.success(service.processQuery(question, authentication.getName())));
    }

    /**
     * GET /api/v1/copilot/history
     * Returns the AI query history for the current pharmacy.
     */
    @GetMapping("/history")
    public ResponseEntity<ApiResponse<List<AiCopilotQuery>>> getHistory() {
        return ResponseEntity.ok(ApiResponse.success(service.getQueryHistory()));
    }
}
