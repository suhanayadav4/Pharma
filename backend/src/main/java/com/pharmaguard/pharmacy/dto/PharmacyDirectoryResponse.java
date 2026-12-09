package com.pharmaguard.pharmacy.dto;

import java.util.UUID;

public record PharmacyDirectoryResponse(
        UUID pharmacyId,
        String name,
        String phone,
        String address,
        String city,
        String state,
        Double latitude,
        Double longitude,
        String openingHours,
        String website,
        boolean onlineDeliveryEnabled,
        boolean medicineAvailable,
        Double distanceKm
) {}