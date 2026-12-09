package com.pharmaguard.admin;

import java.time.LocalDate;
import java.util.UUID;

public record AdminUserResponse(
        UUID userId,
        String fullName,
        String email,
        String phone,
        String role,
        String status,
        String licenseNumber,
        String licenseIssuer,
        LocalDate licenseExpiry,
        String pharmacistCouncil,
        String pharmacistQualification,
        String pharmacyName,
        String pharmacyLicenseNumber,
        String pharmacyAddress,
        String pharmacyCity,
        String pharmacyState,
        String manufacturerName,
        String manufacturerAddress,
        String manufacturerCity,
        String manufacturerState,
        String representativeName,
        String representativeTitle,
        boolean licenseDocumentAvailable
) {}
