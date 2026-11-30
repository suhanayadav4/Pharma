package com.pharmaguard.pharmacy;

import com.pharmaguard.common.exception.PharmacyIsolationException;

import java.util.UUID;

/**
 * ThreadLocal container holding the currently authenticated Pharmacy Tenant ID.
 * Guarantees strict multi-tenant isolation across all repository queries.
 */
public final class PharmacyContextHolder {

    private static final ThreadLocal<UUID> CURRENT_PHARMACY = new ThreadLocal<>();

    private PharmacyContextHolder() {
    }

    public static void setPharmacyId(UUID pharmacyId) {
        CURRENT_PHARMACY.set(pharmacyId);
    }

    public static UUID getPharmacyId() {
        return CURRENT_PHARMACY.get();
    }

    public static UUID getRequiredPharmacyId() {
        UUID id = CURRENT_PHARMACY.get();
        if (id == null) {
            throw new IllegalStateException("No active pharmacy tenant found in current security context");
        }
        return id;
    }

    public static void validateTenantAccess(UUID targetPharmacyId) {
        UUID current = CURRENT_PHARMACY.get();
        if (current != null && targetPharmacyId != null && !current.equals(targetPharmacyId)) {
            throw new PharmacyIsolationException(targetPharmacyId, current);
        }
    }

    public static void clear() {
        CURRENT_PHARMACY.remove();
    }
}
