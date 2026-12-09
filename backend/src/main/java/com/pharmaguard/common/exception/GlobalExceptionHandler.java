package com.pharmaguard.common.exception;

import com.pharmaguard.common.api.ApiError;
import com.pharmaguard.common.api.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

/**
 * Centralized exception interceptor for all REST controllers in PharmaGuard 360.
 * Ensures uniform error envelopes and standard HTTP status codes.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * Handles DTO validation failures triggered by @Valid annotations.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<ApiError>> handleValidationExceptions(
            MethodArgumentNotValidException ex, HttpServletRequest request) {
        
        Map<String, String> errors = new HashMap<>();
        for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
            errors.put(fieldError.getField(), fieldError.getDefaultMessage());
        }

        ApiError apiError = new ApiError(
                "VALIDATION_FAILED",
                "Request validation failed on one or more fields",
                request.getRequestURI(),
                errors
        );

        log.warn("Validation error on path {}: {}", request.getRequestURI(), errors);
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error("Validation failed", HttpStatus.BAD_REQUEST.value(), apiError));
    }

    /**
     * Handles database entity or resource lookup misses (404).
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiResponse<ApiError>> handleResourceNotFound(
            ResourceNotFoundException ex, HttpServletRequest request) {

        ApiError apiError = new ApiError(
                "RESOURCE_NOT_FOUND",
                ex.getMessage(),
                request.getRequestURI()
        );

        log.info("Resource not found: {}", ex.getMessage());
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.error(ex.getMessage(), HttpStatus.NOT_FOUND.value(), apiError));
    }

    /**
     * Handles business rule violations such as dispensing recalled or expired batches (422).
     */
    @ExceptionHandler(BusinessRuleViolationException.class)
    public ResponseEntity<ApiResponse<ApiError>> handleBusinessRuleViolation(
            BusinessRuleViolationException ex, HttpServletRequest request) {

        ApiError apiError = new ApiError(
                ex.getRuleCode(),
                ex.getMessage(),
                request.getRequestURI()
        );

        log.warn("Business rule violation [{}]: {}", ex.getRuleCode(), ex.getMessage());
        return ResponseEntity
                .status(HttpStatus.UNPROCESSABLE_ENTITY)
                .body(ApiResponse.error(ex.getMessage(), HttpStatus.UNPROCESSABLE_ENTITY.value(), apiError));
    }

    /**
     * Handles cross-pharmacy unauthorized data access attempts (403).
     */
    @ExceptionHandler(PharmacyIsolationException.class)
    public ResponseEntity<ApiResponse<ApiError>> handlePharmacyIsolation(
            PharmacyIsolationException ex, HttpServletRequest request) {

        ApiError apiError = new ApiError(
                "PHARMACY_DATA_ISOLATION_VIOLATION",
                ex.getMessage(),
                request.getRequestURI()
        );

        log.error("SECURITY ALERT - Cross-pharmacy access breach attempt: {}", ex.getMessage());
        return ResponseEntity
                .status(HttpStatus.FORBIDDEN)
                .body(ApiResponse.error("Access denied across pharmacy boundaries", HttpStatus.FORBIDDEN.value(), apiError));
    }

    /**
     * Handles illegal arguments or states (400).
     */
    @ExceptionHandler({IllegalArgumentException.class, IllegalStateException.class})
    public ResponseEntity<ApiResponse<ApiError>> handleBadRequestExceptions(
            RuntimeException ex, HttpServletRequest request) {

        ApiError apiError = new ApiError(
                "BAD_REQUEST",
                ex.getMessage(),
                request.getRequestURI()
        );

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error(ex.getMessage(), HttpStatus.BAD_REQUEST.value(), apiError));
    }

    /**
     * Handles Spring Security authentication exceptions (401).
     */
    @ExceptionHandler({BadCredentialsException.class, UsernameNotFoundException.class})
    public ResponseEntity<ApiResponse<ApiError>> handleAuthenticationFailure(
            RuntimeException ex, HttpServletRequest request) {

        ApiError apiError = new ApiError(
                "INVALID_CREDENTIALS",
                "Email or password is incorrect",
                request.getRequestURI()
        );

        log.warn("Authentication failed on path {}", request.getRequestURI());
        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(ApiResponse.error("Unauthorized", HttpStatus.UNAUTHORIZED.value(), apiError));
    }

    /**
     * Handles method-level role checks (403).
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiResponse<ApiError>> handleAccessDenied(
            AccessDeniedException ex, HttpServletRequest request) {
        ApiError apiError = new ApiError(
                "ACCESS_DENIED",
                "You are not authorized to perform this action",
                request.getRequestURI()
        );
        log.warn("Access denied on path {}", request.getRequestURI());
        return ResponseEntity
                .status(HttpStatus.FORBIDDEN)
                .body(ApiResponse.error("Forbidden", HttpStatus.FORBIDDEN.value(), apiError));
    }

    /**
     * Catch-all fallback for uncaught system exceptions (500).
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<ApiError>> handleAllUncaughtExceptions(
            Exception ex, HttpServletRequest request) {

        log.error("Unhandled server exception on path {}: ", request.getRequestURI(), ex);

        ApiError apiError = new ApiError(
                "INTERNAL_SERVER_ERROR",
                "An unexpected internal error occurred. Please contact system administrator.",
                request.getRequestURI()
        );

        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error("Internal Server Error", HttpStatus.INTERNAL_SERVER_ERROR.value(), apiError));
    }
}
