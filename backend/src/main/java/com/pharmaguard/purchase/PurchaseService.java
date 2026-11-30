package com.pharmaguard.purchase;

import com.pharmaguard.common.exception.BusinessRuleViolationException;
import com.pharmaguard.common.exception.ResourceNotFoundException;
import com.pharmaguard.inventory.InventoryBatch;
import com.pharmaguard.inventory.InventoryBatchRepository;
import com.pharmaguard.inventory.MovementType;
import com.pharmaguard.inventory.StockMovementLedgerService;
import com.pharmaguard.medicine.Medicine;
import com.pharmaguard.medicine.MedicineRepository;
import com.pharmaguard.pharmacy.PharmacyContextHolder;
import com.pharmaguard.purchase.dto.PurchaseItemRequest;
import com.pharmaguard.purchase.dto.PurchaseRequest;
import com.pharmaguard.purchase.dto.PurchaseResponse;
import com.pharmaguard.supplier.Supplier;
import com.pharmaguard.supplier.SupplierRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class PurchaseService {

    private final PurchaseRepository purchaseRepository;
    private final SupplierRepository supplierRepository;
    private final MedicineRepository medicineRepository;
    private final InventoryBatchRepository batchRepository;
    private final StockMovementLedgerService ledgerService;

    public PurchaseService(PurchaseRepository purchaseRepository,
                           SupplierRepository supplierRepository,
                           MedicineRepository medicineRepository,
                           InventoryBatchRepository batchRepository,
                           StockMovementLedgerService ledgerService) {
        this.purchaseRepository = purchaseRepository;
        this.supplierRepository = supplierRepository;
        this.medicineRepository = medicineRepository;
        this.batchRepository = batchRepository;
        this.ledgerService = ledgerService;
    }

    @Transactional
    public PurchaseResponse createPurchase(PurchaseRequest request, String performedBy) {
        UUID pharmacyId = PharmacyContextHolder.getRequiredPharmacyId();

        Supplier supplier = supplierRepository.findByIdAndPharmacyId(request.getSupplierId(), pharmacyId)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier", "id", request.getSupplierId()));

        if (purchaseRepository.existsByPharmacyIdAndInvoiceNumber(pharmacyId, request.getInvoiceNumber())) {
            throw new BusinessRuleViolationException(
                    "INVOICE_ALREADY_EXISTS",
                    "A purchase invoice with number '" + request.getInvoiceNumber() + "' already exists for your pharmacy"
            );
        }

        double calculatedTotal = 0.0;
        for (PurchaseItemRequest itemReq : request.getItems()) {
            calculatedTotal += (itemReq.getQuantity() * itemReq.getPurchasePrice());
        }

        Purchase purchase = new Purchase(
                pharmacyId,
                supplier.getId(),
                request.getInvoiceNumber(),
                request.getInvoiceDate(),
                calculatedTotal + request.getTaxAmount(),
                request.getTaxAmount()
        );

        for (PurchaseItemRequest itemReq : request.getItems()) {
            Medicine medicine = medicineRepository.findById(itemReq.getMedicineId())
                    .orElseThrow(() -> new ResourceNotFoundException("Medicine", "id", itemReq.getMedicineId()));

            double lineTotal = itemReq.getQuantity() * itemReq.getPurchasePrice();
            PurchaseItem item = new PurchaseItem(
                    medicine.getId(),
                    itemReq.getBatchNumber(),
                    itemReq.getMfgDate(),
                    itemReq.getExpDate(),
                    itemReq.getQuantity(),
                    itemReq.getPurchasePrice(),
                    itemReq.getMrp(),
                    lineTotal
            );
            purchase.addItem(item);

            // Upsert batch or increase quantity
            Optional<InventoryBatch> existingBatchOpt = batchRepository.findByPharmacyIdAndBatchNumber(pharmacyId, itemReq.getBatchNumber());
            InventoryBatch batch;
            int prevQty = 0;

            if (existingBatchOpt.isPresent()) {
                batch = existingBatchOpt.get();
                prevQty = batch.getQuantityAvailable();
                batch.setQuantityAvailable(prevQty + itemReq.getQuantity());
                batch.setPurchasePrice(itemReq.getPurchasePrice());
                batch.setMrp(itemReq.getMrp());
            } else {
                batch = new InventoryBatch(
                        pharmacyId,
                        medicine.getId(),
                        supplier.getId(),
                        itemReq.getBatchNumber(),
                        itemReq.getMfgDate(),
                        itemReq.getExpDate(),
                        itemReq.getPurchasePrice(),
                        itemReq.getMrp(),
                        itemReq.getMrp(), // default selling price to MRP
                        itemReq.getQuantity(),
                        medicine.getStorageCondition(),
                        "RACK-DEFAULT"
                );
            }
            batch = batchRepository.save(batch);

            // Ledger record
            ledgerService.recordMovement(
                    pharmacyId,
                    batch.getId(),
                    medicine.getId(),
                    MovementType.PURCHASE_INTAKE,
                    itemReq.getQuantity(),
                    prevQty,
                    batch.getQuantityAvailable(),
                    "PURCHASE_INVOICE",
                    request.getInvoiceNumber(),
                    "Purchase invoice intake: " + request.getInvoiceNumber(),
                    performedBy
            );
        }

        purchase = purchaseRepository.save(purchase);
        return mapToResponse(purchase, supplier.getName());
    }

    @Transactional(readOnly = true)
    public List<PurchaseResponse> getPurchases() {
        UUID pharmacyId = PharmacyContextHolder.getRequiredPharmacyId();
        return purchaseRepository.findByPharmacyIdOrderByInvoiceDateDesc(pharmacyId).stream()
                .map(p -> {
                    String supName = supplierRepository.findById(p.getSupplierId())
                            .map(Supplier::getName)
                            .orElse("Unknown Supplier");
                    return mapToResponse(p, supName);
                })
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public PurchaseResponse getPurchaseById(UUID id) {
        UUID pharmacyId = PharmacyContextHolder.getRequiredPharmacyId();
        Purchase purchase = purchaseRepository.findByIdAndPharmacyId(id, pharmacyId)
                .orElseThrow(() -> new ResourceNotFoundException("Purchase", "id", id));

        String supName = supplierRepository.findById(purchase.getSupplierId())
                .map(Supplier::getName)
                .orElse("Unknown Supplier");

        return mapToResponse(purchase, supName);
    }

    private PurchaseResponse mapToResponse(Purchase p, String supplierName) {
        return new PurchaseResponse(
                p.getId(),
                p.getPharmacyId(),
                p.getSupplierId(),
                supplierName,
                p.getInvoiceNumber(),
                p.getInvoiceDate(),
                p.getTotalAmount(),
                p.getTaxAmount(),
                p.getStatus(),
                p.getItems().size(),
                p.getCreatedAt()
        );
    }
}
