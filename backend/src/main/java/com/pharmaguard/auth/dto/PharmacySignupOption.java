package com.pharmaguard.auth.dto;

import java.util.UUID;

public record PharmacySignupOption(UUID pharmacyId, String name, String city, String state) {}
