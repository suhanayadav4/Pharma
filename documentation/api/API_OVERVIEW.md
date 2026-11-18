# PharmaGuard 360 — REST API Specification & Developer Guide

> **Base URL:** `http://localhost:8081/api/v1`  
> **API Version:** 1.0.0  
> **Default Encoding:** UTF-8  
> **Content-Type:** `application/json`  

---

## 1. General API Principles

All RESTful endpoints in PharmaGuard 360 follow uniform request and response contracts.

### 1.1 Success Response Envelope (`ApiResponse<T>`)
Every successful API request returns an HTTP 2xx status code and wraps the payload inside a uniform envelope:

```json
{
  "success": true,
  "message": "Operation completed successfully",
  "data": { ... },
  "statusCode": 200,
  "timestamp": "2026-11-18T03:00:00.000Z"
}
```

### 1.2 Error Response Envelope (`ApiError`)
When a request fails, the API returns a structured error object indicating the exact error code and field-level validation breakdowns:

```json
{
  "success": false,
  "message": "Validation failed on one or more fields",
  "data": {
    "errorCode": "VALIDATION_FAILED",
    "message": "Request validation failed on one or more fields",
    "path": "/api/v1/purchases",
    "validationErrors": {
      "batchNumber": "Batch number must not be blank",
      "expiryDate": "Expiry date must be in the future"
    },
    "timestamp": "2026-11-18T03:00:00.000Z"
  },
  "statusCode": 400,
  "timestamp": "2026-11-18T03:00:00.000Z"
}
```

### 1.3 HTTP Status Code Mapping Matrix

| Status Code | Meaning | When It Is Used in PharmaGuard 360 |
|---|---|---|
| **200 OK** | Success | Successful `GET`, `PUT`, or standard query. |
| **201 Created** | Created | Successful resource creation (`POST`), e.g., new batch intake, new pharmacy. |
| **400 Bad Request** | Bad Input | Malformed JSON or DTO validation failures (`@NotNull`, `@Size`, etc.). |
| **401 Unauthorized** | Unauthenticated | Missing or expired JWT token. |
| **403 Forbidden** | Access Denied | Insufficient role permissions or cross-pharmacy data isolation violation (`PharmacyIsolationException`). |
| **404 Not Found** | Missing Resource | Entity ID does not exist in the database (`ResourceNotFoundException`). |
| **422 Unprocessable** | Business Rule Violation | Request syntax is valid, but violates clinical, pharmacy, or regulatory rules (e.g., selling recalled stock or expired medicine). |
| **500 Server Error** | Internal Error | Unhandled server error. Stack trace is sanitized to prevent leakage. |

---

## 2. Authentication & Headers

Protected endpoints require the standard HTTP Bearer token header:

```http
Authorization: Bearer <JWT_ACCESS_TOKEN>
Content-Type: application/json
```

---

## 3. Implemented Endpoints (Part 1 Foundation)

### 3.1 Service Liveness Probe
Checks if the Spring Boot application is running and accessible.

* **Endpoint:** `GET /api/v1/health`
* **Security:** Public
* **Response (HTTP 200):**
```json
{
  "success": true,
  "message": "Service is healthy and operating normally",
  "data": {
    "status": "UP",
    "service": "pharmaguard-backend",
    "environment": "dev",
    "timestamp": "2026-11-18T03:19:35.485Z"
  },
  "statusCode": 200,
  "timestamp": "2026-11-18T03:19:35.485Z"
}
```

---

### 3.2 System Diagnostics & Telemetry
Returns operational telemetry including JVM memory stats, active Spring profiles, uptime, and database connection details.

* **Endpoint:** `GET /api/v1/system/status`
* **Security:** Public (Can be restricted to `SYSTEM_ADMIN` in production)
* **Response (HTTP 200):**
```json
{
  "success": true,
  "message": "System diagnostics retrieved successfully",
  "data": {
    "applicationName": "pharmaguard-backend",
    "version": "1.0.0",
    "javaVersion": "17.0.12 (Oracle Corporation)",
    "activeProfiles": [
      "dev"
    ],
    "uptimeSeconds": 42,
    "memory": {
      "usedMb": 118,
      "freeMb": 138,
      "totalAllocatedMb": 256,
      "maxAvailableMb": 4060
    },
    "database": {
      "status": "CONNECTED",
      "productName": "H2",
      "productVersion": "2.2.224 (2023-09-17)",
      "driverName": "H2 JDBC Driver"
    },
    "timestamp": "2026-11-18T03:19:40.123Z"
  },
  "statusCode": 200,
  "timestamp": "2026-11-18T03:19:40.123Z"
}
```

---

## 4. Interactive Swagger UI & OpenAPI Specification

PharmaGuard 360 includes interactive Swagger documentation powered by SpringDoc OpenAPI 3.

* **Swagger UI Web Sandbox:** [http://localhost:8081/swagger-ui.html](http://localhost:8081/swagger-ui.html)
* **OpenAPI 3 Raw JSON Spec:** [http://localhost:8081/v3/api-docs](http://localhost:8081/v3/api-docs)

You can test endpoints, inspect schemas, and verify response formats directly from your browser.
