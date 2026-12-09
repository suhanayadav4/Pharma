package com.pharmaguard.admin;

public record AdminOverviewResponse(
        String systemStatus,
        long activePharmacies,
        long totalUsers,
        long medicineCatalogueEntries,
        long trackedBatches,
        long recalledBatches,
        long recallNotices,
        long manufacturerApplications
) {}
