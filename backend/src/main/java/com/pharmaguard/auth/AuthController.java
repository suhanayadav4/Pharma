package com.pharmaguard.auth;

import com.pharmaguard.auth.dto.AuthResponse;
import com.pharmaguard.auth.dto.LoginRequest;
import com.pharmaguard.auth.dto.PharmacySignupOption;
import com.pharmaguard.auth.dto.RegisterRequest;
import com.pharmaguard.auth.dto.UserProfileResponse;
import com.pharmaguard.common.api.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Authentication & User Access", description = "Endpoints for user registration, JWT login, and profile access")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    @Operation(summary = "Register user account", description = "Creates a new user account with role and optional pharmacy organization binding")
    public ResponseEntity<ApiResponse<AuthResponse>> register(@Valid @RequestBody RegisterRequest request) {
        AuthResponse response = authService.register(request, null);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("User registered successfully", response));
    }

    @PostMapping(value = "/register", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<AuthResponse>> registerProfessional(
            @Valid @RequestPart("request") RegisterRequest request,
            @RequestPart("licenseDocument") MultipartFile licenseDocument) {
        AuthResponse response = authService.register(request, licenseDocument);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("User registered successfully", response));
    }

    @GetMapping("/pharmacy-options")
    @Operation(summary = "List pharmacies accepting public pharmacist applications")
    public ResponseEntity<ApiResponse<List<PharmacySignupOption>>> getPharmacyOptions() {
        return ResponseEntity.ok(ApiResponse.success(
                "Pharmacy options retrieved", authService.getPharmacySignupOptions()));
    }

    @PostMapping("/login")
    @Operation(summary = "Login with email and password", description = "Authenticates user credentials and returns a signed JWT Bearer token")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest request) {
        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(ApiResponse.success("Authentication successful", response));
    }

    @GetMapping("/me")
    @Operation(summary = "Current user profile", description = "Returns the profile, roles, and pharmacy tenant of the authenticated user")
    public ResponseEntity<ApiResponse<UserProfileResponse>> getCurrentUser(Authentication authentication) {
        UserProfileResponse profile = authService.getCurrentUserProfile(authentication.getName());
        return ResponseEntity.ok(ApiResponse.success("Profile retrieved successfully", profile));
    }
}
