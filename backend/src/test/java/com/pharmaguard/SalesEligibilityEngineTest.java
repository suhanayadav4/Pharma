package com.pharmaguard;

import com.pharmaguard.common.exception.BusinessRuleViolationException;
import com.pharmaguard.eligibility.SalesEligibilityEngine;
import com.pharmaguard.eligibility.dto.EligibilityResult;
import com.pharmaguard.inventory.InventoryBatch;
import com.pharmaguard.inventory.InventoryBatchRepository;
import com.pharmaguard.medicine.Medicine;
import com.pharmaguard.medicine.MedicineRepository;
import com.pharmaguard.medicine.RegulatorySchedule;
import com.pharmaguard.prescription.PrescriptionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.BDDMockito.given;

@ExtendWith(MockitoExtension.class)
class SalesEligibilityEngineTest {

    @Mock
    private InventoryBatchRepository batchRepository;

    @Mock
    private MedicineRepository medicineRepository;

    @Mock
    private PrescriptionRepository prescriptionRepository;

    private SalesEligibilityEngine eligibilityEngine;

    private final UUID pharmacyId = UUID.randomUUID();
    private final UUID batchId = UUID.randomUUID();
    private final UUID medicineId = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        eligibilityEngine = new SalesEligibilityEngine(batchRepository, medicineRepository, prescriptionRepository);
    }

    @Test
    @DisplayName("Should HARD-BLOCK sale of recalled batch with RECALL_BLOCKED error")
    void testRecalledBatchBlocked() {
        InventoryBatch batch = new InventoryBatch(pharmacyId, medicineId, null, "BATCH-REC-01",
                LocalDate.now().minusMonths(2), LocalDate.now().plusMonths(12), 10.0, 15.0, 15.0, 100, "ROOM_TEMPERATURE", "RACK-1");
        batch.setStatus("RECALLED");

        Medicine med = new Medicine("Paracetamol 500", "Paracetamol", "TABLET", "500mg", "mg", null, RegulatorySchedule.OTC, false, "ROOM_TEMPERATURE");

        given(batchRepository.findById(batchId)).willReturn(Optional.of(batch));
        given(medicineRepository.findById(medicineId)).willReturn(Optional.of(med));

        BusinessRuleViolationException ex = assertThrows(BusinessRuleViolationException.class, () ->
                eligibilityEngine.validateBatchEligibility(pharmacyId, batchId, 5, null));

        assertEquals("RECALL_BLOCKED", ex.getRuleCode());
        assertTrue(ex.getMessage().contains("DISPENSING BLOCKED"));
    }

    @Test
    @DisplayName("Should HARD-BLOCK sale of expired batch with BATCH_EXPIRED error")
    void testExpiredBatchBlocked() {
        InventoryBatch batch = new InventoryBatch(pharmacyId, medicineId, null, "BATCH-EXP-01",
                LocalDate.now().minusYears(2), LocalDate.now().minusDays(1), 10.0, 15.0, 15.0, 50, "ROOM_TEMPERATURE", "RACK-1");

        Medicine med = new Medicine("Paracetamol 500", "Paracetamol", "TABLET", "500mg", "mg", null, RegulatorySchedule.OTC, false, "ROOM_TEMPERATURE");

        given(batchRepository.findById(batchId)).willReturn(Optional.of(batch));
        given(medicineRepository.findById(medicineId)).willReturn(Optional.of(med));

        BusinessRuleViolationException ex = assertThrows(BusinessRuleViolationException.class, () ->
                eligibilityEngine.validateBatchEligibility(pharmacyId, batchId, 2, null));

        assertEquals("BATCH_EXPIRED", ex.getRuleCode());
    }

    @Test
    @DisplayName("Should pass valid non-recalled, non-expired OTC batch")
    void testValidBatchPasses() {
        InventoryBatch batch = new InventoryBatch(pharmacyId, medicineId, null, "BATCH-OK-01",
                LocalDate.now().minusMonths(1), LocalDate.now().plusMonths(12), 10.0, 15.0, 15.0, 50, "ROOM_TEMPERATURE", "RACK-1");

        Medicine med = new Medicine("Dolo 650", "Paracetamol", "TABLET", "650mg", "mg", null, RegulatorySchedule.OTC, false, "ROOM_TEMPERATURE");

        given(batchRepository.findById(batchId)).willReturn(Optional.of(batch));
        given(medicineRepository.findById(medicineId)).willReturn(Optional.of(med));

        EligibilityResult result = eligibilityEngine.validateBatchEligibility(pharmacyId, batchId, 5, null);
        assertTrue(result.isEligible());
        assertEquals("BATCH-OK-01", result.getBatchNumber());
        assertEquals("Dolo 650", result.getMedicineName());
    }
}
