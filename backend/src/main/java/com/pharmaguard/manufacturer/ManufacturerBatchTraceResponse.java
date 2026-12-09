package com.pharmaguard.manufacturer;

import java.time.LocalDate;
import java.util.UUID;

public record ManufacturerBatchTraceResponse(
        UUID medicineId,
        String brandName,
        String genericName,
        String strength,
        String regulatorySchedule,
        String medicineStatus,
        String batchNumber,
        LocalDate manufacturingDate,
        LocalDate expiryDate,
        String batchStatus,
        boolean batchClear,
        boolean prescriptionRequired,
        String eligibilityReason,
        String pharmacyName,
        String city,
        String state
) {}
