package com.pharmaguard.admin;

import java.util.UUID;

public record AdminAccountResponse(UUID userId, String fullName, String email, String roleName) {}
