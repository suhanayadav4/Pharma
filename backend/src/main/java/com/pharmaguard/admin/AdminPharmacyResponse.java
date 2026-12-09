package com.pharmaguard.admin;

import java.util.UUID;

public record AdminPharmacyResponse(
        UUID pharmacyId,
        String name,
        String city,
        String state,
        String status
) {}
