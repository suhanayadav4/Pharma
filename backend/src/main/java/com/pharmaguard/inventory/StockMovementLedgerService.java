package com.pharmaguard.inventory;

import com.pharmaguard.inventory.dto.StockMovementResponse;
import com.pharmaguard.medicine.Medicine;
import com.pharmaguard.medicine.MedicineRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service managing the Immutable Stock Movement Ledger.
 * Mandates that every inventory quantity modification generates a permanent transaction entry.
 */
@Service
public class StockMovementLedgerService {

    private final StockMovementRepository stockMovementRepository;
    private final MedicineRepository medicineRepository;

    public StockMovementLedgerService(StockMovementRepository stockMovementRepository,
                                      MedicineRepository medicineRepository) {
        this.stockMovementRepository = stockMovementRepository;
        this.medicineRepository = medicineRepository;
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public StockMovement recordMovement(UUID pharmacyId, UUID batchId, UUID medicineId,
                                       MovementType movementType, int deltaQuantity,
                                       int previousQuantity, int newQuantity,
                                       String referenceType, String referenceId,
                                       String reason, String performedBy) {
        StockMovement movement = new StockMovement(
                pharmacyId,
                batchId,
                medicineId,
                movementType,
                deltaQuantity,
                previousQuantity,
                newQuantity,
                referenceType,
                referenceId,
                reason,
                performedBy
        );

        return stockMovementRepository.save(movement);
    }

    @Transactional(readOnly = true)
    public List<StockMovementResponse> getMovementsByPharmacy(UUID pharmacyId) {
        return stockMovementRepository.findByPharmacyIdOrderByCreatedAtDesc(pharmacyId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<StockMovementResponse> getMovementsByBatch(UUID batchId) {
        return stockMovementRepository.findByBatchIdOrderByCreatedAtDesc(batchId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private StockMovementResponse mapToResponse(StockMovement sm) {
        String medName = medicineRepository.findById(sm.getMedicineId())
                .map(Medicine::getBrandName)
                .orElse("Unknown Medicine");

        return new StockMovementResponse(
                sm.getId(),
                sm.getPharmacyId(),
                sm.getBatchId(),
                sm.getMedicineId(),
                medName,
                sm.getMovementType(),
                sm.getQuantity(),
                sm.getPreviousQuantity(),
                sm.getNewQuantity(),
                sm.getReferenceType(),
                sm.getReferenceId(),
                sm.getReason(),
                sm.getPerformedBy(),
                sm.getCreatedAt()
        );
    }
}
