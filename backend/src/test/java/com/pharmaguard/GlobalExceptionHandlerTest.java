package com.pharmaguard;

import com.pharmaguard.common.api.ApiResponse;
import com.pharmaguard.common.exception.BusinessRuleViolationException;
import com.pharmaguard.common.exception.GlobalExceptionHandler;
import com.pharmaguard.common.exception.PharmacyIsolationException;
import com.pharmaguard.common.exception.ResourceNotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();
    private final MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/test");

    @Test
    @DisplayName("ResourceNotFoundException returns 404 with structured error envelope")
    void handleResourceNotFoundException() {
        ResourceNotFoundException ex = new ResourceNotFoundException("Medicine", "id", UUID.randomUUID());
        ResponseEntity<?> response = handler.handleResourceNotFound(ex, request);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        ApiResponse<?> body = (ApiResponse<?>) response.getBody();
        assertNotNull(body);
        assertFalse(body.isSuccess());
        assertEquals(404, body.getStatusCode());
    }

    @Test
    @DisplayName("BusinessRuleViolationException returns 422 Unprocessable Entity")
    void handleBusinessRuleViolationException() {
        BusinessRuleViolationException ex = new BusinessRuleViolationException("RECALL_BLOCK", "Batch is under regulatory recall");
        ResponseEntity<?> response = handler.handleBusinessRuleViolation(ex, request);

        assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, response.getStatusCode());
        ApiResponse<?> body = (ApiResponse<?>) response.getBody();
        assertNotNull(body);
        assertFalse(body.isSuccess());
        assertEquals(422, body.getStatusCode());
    }

    @Test
    @DisplayName("PharmacyIsolationException returns 403 Forbidden")
    void handlePharmacyIsolationException() {
        PharmacyIsolationException ex = new PharmacyIsolationException(UUID.randomUUID(), UUID.randomUUID());
        ResponseEntity<?> response = handler.handlePharmacyIsolation(ex, request);

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        ApiResponse<?> body = (ApiResponse<?>) response.getBody();
        assertNotNull(body);
        assertFalse(body.isSuccess());
        assertEquals(403, body.getStatusCode());
    }
}
