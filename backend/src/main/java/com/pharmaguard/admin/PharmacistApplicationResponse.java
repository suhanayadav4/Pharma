package com.pharmaguard.admin;

import java.time.LocalDate;
import java.util.UUID;

public record PharmacistApplicationResponse(
        UUID userId,
        String fullName,
        String email,
        String licenseNumber,
        String pharmacistCouncil,
        String qualification,
        LocalDate licenseExpiry,
        String pharmacyName,
        String pharmacyLicenseNumber,
        String pharmacyAddress,
        String city,
        String state,
        String postalCode,
        boolean licenseDocumentAvailable
) {}
