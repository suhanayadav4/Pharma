package com.pharmaguard.manufacturer;

import com.pharmaguard.auth.UserPrincipal;
import com.pharmaguard.common.api.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/manufacturer")
@PreAuthorize("hasAuthority('ROLE_MANUFACTURER')")
public class ManufacturerTraceController {

    private final ManufacturerTraceService traceService;

    public ManufacturerTraceController(ManufacturerTraceService traceService) {
        this.traceService = traceService;
    }

    @GetMapping("/traceability")
    public ResponseEntity<ApiResponse<List<ManufacturerBatchTraceResponse>>> getTraceability(Authentication authentication) {
        UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();
        if (principal.getManufacturerId() == null) {
            throw new org.springframework.security.access.AccessDeniedException("Manufacturer identity is not linked to this account");
        }
        return ResponseEntity.ok(ApiResponse.success(
                "Manufacturer batch traceability retrieved",
                traceService.getTraceability(principal.getManufacturerId())));
    }
}
