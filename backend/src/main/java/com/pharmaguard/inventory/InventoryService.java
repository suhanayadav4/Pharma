package com.pharmaguard.inventory;

import com.pharmaguard.common.exception.BusinessRuleViolationException;
import com.pharmaguard.common.exception.ResourceNotFoundException;
import com.pharmaguard.inventory.dto.BatchCreateRequest;
import com.pharmaguard.inventory.dto.BatchResponse;
import com.pharmaguard.medicine.Medicine;
import com.pharmaguard.medicine.MedicineRepository;
import com.pharmaguard.pharmacy.PharmacyContextHolder;
import com.pharmaguard.supplier.Supplier;
import com.pharmaguard.supplier.SupplierRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class InventoryService {

    private final InventoryBatchRepository batchRepository;
    private final MedicineRepository medicineRepository;
    private final SupplierRepository supplierRepository;
    private final StockMovementLedgerService ledgerService;

    public InventoryService(InventoryBatchRepository batchRepository,
                            MedicineRepository medicineRepository,
                            SupplierRepository supplierRepository,
                            StockMovementLedgerService ledgerService) {
        this.batchRepository = batchRepository;
        this.medicineRepository = medicineRepository;
        this.supplierRepository = supplierRepository;
        this.ledgerService = ledgerService;
    }

    @Transactional
    public BatchResponse createBatch(BatchCreateRequest request, String performedBy) {
        UUID pharmacyId = PharmacyContextHolder.getRequiredPharmacyId();

        Medicine medicine = medicineRepository.findById(request.getMedicineId())
                .orElseThrow(() -> new ResourceNotFoundException("Medicine", "id", request.getMedicineId()));

        if (request.getSupplierId() != null && !supplierRepository.existsById(request.getSupplierId())) {
            throw new ResourceNotFoundException("Supplier", "id", request.getSupplierId());
        }

        Optional<InventoryBatch> existing = batchRepository.findByPharmacyIdAndBatchNumber(pharmacyId, request.getBatchNumber());
        if (existing.isPresent()) {
            throw new BusinessRuleViolationException("BATCH_ALREADY_EXISTS",
                    "A batch with number '" + request.getBatchNumber() + "' already exists in this pharmacy");
        }

        InventoryBatch batch = new InventoryBatch(
                pharmacyId,
                medicine.getId(),
                request.getSupplierId(),
                request.getBatchNumber(),
                request.getManufacturingDate(),
                request.getExpiryDate(),
                request.getPurchasePrice(),
                request.getMrp(),
                request.getSellingPrice(),
                request.getQuantity(),
                request.getStorageCondition(),
                request.getRackLocation()
        );

        batch = batchRepository.save(batch);

        // Record initial stock intake in immutable ledger
        ledgerService.recordMovement(
                pharmacyId,
                batch.getId(),
                medicine.getId(),
                MovementType.PURCHASE_INTAKE,
                request.getQuantity(),
                0,
                request.getQuantity(),
                "MANUAL_INTAKE",
                batch.getId().toString(),
                "Initial batch intake",
                performedBy
        );

        return mapToResponse(batch);
    }

    @Transactional(readOnly = true)
    public BatchResponse getBatchById(UUID id) {
        UUID pharmacyId = PharmacyContextHolder.getRequiredPharmacyId();
        InventoryBatch batch = batchRepository.findByIdAndPharmacyId(id, pharmacyId)
                .orElseThrow(() -> new ResourceNotFoundException("InventoryBatch", "id", id));
        return mapToResponse(batch);
    }

    @Transactional(readOnly = true)
    public List<BatchResponse> getAllBatches() {
        UUID pharmacyId = PharmacyContextHolder.getRequiredPharmacyId();
        return batchRepository.findByPharmacyId(pharmacyId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<BatchResponse> getBatchesForMedicine(UUID medicineId) {
        UUID pharmacyId = PharmacyContextHolder.getRequiredPharmacyId();
        return batchRepository.findByPharmacyIdAndMedicineId(pharmacyId, medicineId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<BatchResponse> getNearExpiryBatches(int daysThreshold) {
        UUID pharmacyId = PharmacyContextHolder.getRequiredPharmacyId();
        LocalDate now = LocalDate.now();
        LocalDate threshold = now.plusDays(daysThreshold);
        return batchRepository.findByPharmacyIdAndExpiryDateBetween(pharmacyId, now, threshold).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public BatchResponse adjustStock(UUID batchId, int newQuantity, String reason, String performedBy) {
        UUID pharmacyId = PharmacyContextHolder.getRequiredPharmacyId();
        InventoryBatch batch = batchRepository.findByIdAndPharmacyId(batchId, pharmacyId)
                .orElseThrow(() -> new ResourceNotFoundException("InventoryBatch", "id", batchId));

        int prevQty = batch.getQuantityAvailable();
        int delta = newQuantity - prevQty;
        batch.setQuantityAvailable(newQuantity);

        batch = batchRepository.save(batch);

        ledgerService.recordMovement(
                pharmacyId,
                batch.getId(),
                batch.getMedicineId(),
                MovementType.STOCK_ADJUSTMENT,
                delta,
                prevQty,
                newQuantity,
                "MANUAL_ADJUSTMENT",
                batch.getId().toString(),
                reason,
                performedBy
        );

        return mapToResponse(batch);
    }

    @Transactional
    public BatchResponse quarantineBatch(UUID batchId, String reason, String performedBy) {
        UUID pharmacyId = PharmacyContextHolder.getRequiredPharmacyId();
        InventoryBatch batch = batchRepository.findByIdAndPharmacyId(batchId, pharmacyId)
                .orElseThrow(() -> new ResourceNotFoundException("InventoryBatch", "id", batchId));

        int prevAvailable = batch.getQuantityAvailable();
        batch.setStatus("QUARANTINED");
        batch.setQuantityQuarantined(batch.getQuantityQuarantined() + prevAvailable);
        batch.setQuantityAvailable(0);

        batch = batchRepository.save(batch);

        ledgerService.recordMovement(
                pharmacyId,
                batch.getId(),
                batch.getMedicineId(),
                MovementType.RECALL_QUARANTINE,
                -prevAvailable,
                prevAvailable,
                0,
                "QUARANTINE_ACTION",
                batch.getId().toString(),
                reason,
                performedBy
        );

        return mapToResponse(batch);
    }

    public BatchResponse mapToResponse(InventoryBatch b) {
        String brandName = medicineRepository.findById(b.getMedicineId())
                .map(Medicine::getBrandName)
                .orElse("Unknown Brand");

        String genericName = medicineRepository.findById(b.getMedicineId())
                .map(Medicine::getGenericName)
                .orElse("Unknown Generic");

        String supplierName = null;
        if (b.getSupplierId() != null) {
            supplierName = supplierRepository.findById(b.getSupplierId())
                    .map(Supplier::getName)
                    .orElse(null);
        }

        return new BatchResponse(
                b.getId(),
                b.getPharmacyId(),
                b.getMedicineId(),
                brandName,
                genericName,
                b.getSupplierId(),
                supplierName,
                b.getBatchNumber(),
                b.getManufacturingDate(),
                b.getExpiryDate(),
                b.getPurchasePrice(),
                b.getMrp(),
                b.getSellingPrice(),
                b.getQuantityAvailable(),
                b.getQuantityReserved(),
                b.getQuantityQuarantined(),
                b.getStorageCondition(),
                b.getStatus(),
                b.getRackLocation(),
                b.isExpired(),
                b.isSaleEligible(),
                b.getCreatedAt()
        );
    }
}
