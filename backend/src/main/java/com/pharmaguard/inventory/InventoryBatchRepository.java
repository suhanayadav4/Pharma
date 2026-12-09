package com.pharmaguard.inventory;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface InventoryBatchRepository extends JpaRepository<InventoryBatch, UUID> {
    List<InventoryBatch> findByPharmacyId(UUID pharmacyId);
    Optional<InventoryBatch> findByIdAndPharmacyId(UUID id, UUID pharmacyId);
    Optional<InventoryBatch> findByPharmacyIdAndBatchNumber(UUID pharmacyId, String batchNumber);
    List<InventoryBatch> findByPharmacyIdAndMedicineId(UUID pharmacyId, UUID medicineId);
    List<InventoryBatch> findByPharmacyIdAndStatus(UUID pharmacyId, String status);
    List<InventoryBatch> findByPharmacyIdAndExpiryDateBetween(UUID pharmacyId, LocalDate start, LocalDate end);
    List<InventoryBatch> findByPharmacyIdAndExpiryDateBefore(UUID pharmacyId, LocalDate date);
    List<InventoryBatch> findByBatchNumber(String batchNumber); // Used across pharmacies by DrugTrace recall scanner
    List<InventoryBatch> findByMedicineIdInAndStatusIgnoreCaseAndExpiryDateAfterAndQuantityAvailableGreaterThan(
            List<UUID> medicineIds, String status, LocalDate expiryDate, int quantityAvailable);
    List<InventoryBatch> findByMedicineIdIn(List<UUID> medicineIds);
    long countByStatusIgnoreCase(String status);
}
