package com.pharmaguard.common.exception;

import java.util.UUID;

/**
 * Thrown when a request attempts to access or modify data belonging to another independent pharmacy
 * without explicit network-sharing authorization. Enforces strict multi-tenant pharmacy data isolation.
 */
public class PharmacyIsolationException extends RuntimeException {

    private UUID requestedPharmacyId;
    private UUID currentPharmacyId;

    public PharmacyIsolationException(String message) {
        super(message);
    }

    public PharmacyIsolationException(UUID requestedPharmacyId, UUID currentPharmacyId) {
        super(String.format("Cross-pharmacy access denied: Authenticated pharmacy '%s' cannot access private tenant data of pharmacy '%s'",
                currentPharmacyId, requestedPharmacyId));
        this.requestedPharmacyId = requestedPharmacyId;
        this.currentPharmacyId = currentPharmacyId;
    }

    public UUID getRequestedPharmacyId() {
        return requestedPharmacyId;
    }

    public UUID getCurrentPharmacyId() {
        return currentPharmacyId;
    }
}
