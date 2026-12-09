package com.pharmaguard.admin;

import java.time.LocalDate;
import java.util.UUID;

public record ManufacturerApplicationResponse(
        UUID userId,
        String companyName,
        String licenseNumber,
        String licenseIssuer,
        LocalDate licenseExpiry,
        String address,
        String city,
        String state,
        String postalCode,
        String country,
        String representativeName,
        String representativeTitle,
        String contactEmail,
        String contactPhone,
        boolean licenseDocumentAvailable
) {}
