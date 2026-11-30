package com.pharmaguard.inventory;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface StockMovementRepository extends JpaRepository<StockMovement, UUID> {
    List<StockMovement> findByPharmacyIdOrderByCreatedAtDesc(UUID pharmacyId);
    List<StockMovement> findByBatchIdOrderByCreatedAtDesc(UUID batchId);
    List<StockMovement> findByPharmacyIdAndMedicineIdOrderByCreatedAtDesc(UUID pharmacyId, UUID medicineId);
}
