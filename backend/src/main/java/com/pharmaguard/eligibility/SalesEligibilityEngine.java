package com.pharmaguard.eligibility;

import com.pharmaguard.common.exception.BusinessRuleViolationException;
import com.pharmaguard.common.exception.PharmacyIsolationException;
import com.pharmaguard.common.exception.ResourceNotFoundException;
import com.pharmaguard.eligibility.dto.EligibilityCheckRequest;
import com.pharmaguard.eligibility.dto.EligibilityResult;
import com.pharmaguard.inventory.InventoryBatch;
import com.pharmaguard.inventory.InventoryBatchRepository;
import com.pharmaguard.medicine.Medicine;
import com.pharmaguard.medicine.MedicineRepository;
import com.pharmaguard.medicine.RegulatorySchedule;
import com.pharmaguard.pharmacy.PharmacyContextHolder;
import com.pharmaguard.prescription.Prescription;
import com.pharmaguard.prescription.PrescriptionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Sales Eligibility Engine: The core risk mitigation and dispensing compliance validator.
 * Enforces hard backend rules preventing the sale of recalled, expired, quarantined,
 * or unverified prescription-scheduled drugs.
 */
@Service
public class SalesEligibilityEngine {

    private final InventoryBatchRepository batchRepository;
    private final MedicineRepository medicineRepository;
    private final PrescriptionRepository prescriptionRepository;

    public SalesEligibilityEngine(InventoryBatchRepository batchRepository,
                                  MedicineRepository medicineRepository,
                                  PrescriptionRepository prescriptionRepository) {
        this.batchRepository = batchRepository;
        this.medicineRepository = medicineRepository;
        this.prescriptionRepository = prescriptionRepository;
    }

    @Transactional(readOnly = true)
    public EligibilityResult validateSaleEligibility(EligibilityCheckRequest request) {
        UUID currentPharmacyId = PharmacyContextHolder.getRequiredPharmacyId();
        return validateBatchEligibility(currentPharmacyId, request.getBatchId(), request.getQuantity(), request.getPrescriptionId());
    }

    @Transactional(readOnly = true)
    public EligibilityResult validateBatchEligibility(UUID pharmacyId, UUID batchId, int requestedQty, UUID prescriptionId) {
        // 1. Batch Existence Check
        InventoryBatch batch = batchRepository.findById(batchId)
                .orElseThrow(() -> new ResourceNotFoundException("InventoryBatch", "id", batchId));

        // 2. Multi-Tenant Ownership Check
        if (!batch.getPharmacyId().equals(pharmacyId)) {
            throw new PharmacyIsolationException(batch.getPharmacyId(), pharmacyId);
        }

        Medicine medicine = medicineRepository.findById(batch.getMedicineId())
                .orElseThrow(() -> new ResourceNotFoundException("Medicine", "id", batch.getMedicineId()));

        // 3. Recall Hard-Block Check (Section 3 Module 3)
        if ("RECALLED".equalsIgnoreCase(batch.getStatus())) {
            throw new BusinessRuleViolationException(
                    "RECALL_BLOCKED",
                    String.format("DISPENSING BLOCKED: Batch '%s' of '%s' is subject to an active regulatory recall notice. Immediate quarantine required.",
                            batch.getBatchNumber(), medicine.getBrandName())
            );
        }

        // 4. Quarantine & Damage Hard-Block Check
        if ("QUARANTINED".equalsIgnoreCase(batch.getStatus()) || "DAMAGED".equalsIgnoreCase(batch.getStatus())) {
            throw new BusinessRuleViolationException(
                    "BATCH_NOT_SALEABLE",
                    String.format("DISPENSING BLOCKED: Batch '%s' is marked as %s and cannot be sold.",
                            batch.getBatchNumber(), batch.getStatus())
            );
        }

        // 5. Expiry Hard-Block Check
        if (batch.isExpired()) {
            throw new BusinessRuleViolationException(
                    "BATCH_EXPIRED",
                    String.format("DISPENSING BLOCKED: Batch '%s' expired on %s. Expired medicine dispensing is strictly prohibited.",
                            batch.getBatchNumber(), batch.getExpiryDate())
            );
        }

        // 6. Sufficient Stock Availability Check
        if (batch.getQuantityAvailable() < requestedQty) {
            throw new BusinessRuleViolationException(
                    "INSUFFICIENT_STOCK",
                    String.format("Insufficient stock for batch '%s'. Available: %d, Requested: %d",
                            batch.getBatchNumber(), batch.getQuantityAvailable(), requestedQty)
            );
        }

        // 7. Prescription Schedule Compliance Check (Schedule H, H1, X)
        boolean requiresPrescription = medicine.getRegulatorySchedule() == RegulatorySchedule.SCHEDULE_H
                || medicine.getRegulatorySchedule() == RegulatorySchedule.SCHEDULE_H1
                || medicine.getRegulatorySchedule() == RegulatorySchedule.SCHEDULE_X;

        boolean requiresH1Register = medicine.getRegulatorySchedule() == RegulatorySchedule.SCHEDULE_H1;

        if (requiresPrescription) {
            if (prescriptionId == null) {
                throw new BusinessRuleViolationException(
                        "PRESCRIPTION_REQUIRED",
                        String.format("DISPENSING BLOCKED: '%s' is a %s scheduled medicine and requires a valid physician prescription.",
                                medicine.getBrandName(), medicine.getRegulatorySchedule())
                );
            }

            Prescription prescription = prescriptionRepository.findByIdAndPharmacyId(prescriptionId, pharmacyId)
                    .orElseThrow(() -> new ResourceNotFoundException("Prescription", "id", prescriptionId));

            if (!"VERIFIED".equalsIgnoreCase(prescription.getStatus())) {
                throw new BusinessRuleViolationException(
                        "PRESCRIPTION_UNVERIFIED",
                        String.format("DISPENSING BLOCKED: Prescription '%s' is in '%s' status. Licensed pharmacist approval is required prior to dispensing.",
                                prescriptionId, prescription.getStatus())
                );
            }
        }

        // 8. Eligibility Result with Near-Expiry Warnings
        EligibilityResult result = new EligibilityResult(
                true,
                batch.getId(),
                batch.getBatchNumber(),
                medicine.getBrandName(),
                medicine.getRegulatorySchedule().name(),
                "Batch passed all clinical and regulatory safety checks",
                requiresPrescription,
                requiresH1Register
        );

        // Near-expiry alert warning (< 30 days)
        if (batch.getExpiryDate().isBefore(LocalDate.now().plusDays(30))) {
            result.addWarning(String.format("WARNING: Batch '%s' is nearing expiry (%s). Recommend dispensing oldest stock first.",
                    batch.getBatchNumber(), batch.getExpiryDate()));
        }

        return result;
    }
}
