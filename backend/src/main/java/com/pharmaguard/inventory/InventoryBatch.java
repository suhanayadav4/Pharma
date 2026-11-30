package com.pharmaguard.inventory;

import com.pharmaguard.common.entity.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Batch-level inventory tracking entity.
 * Implements strict tenant isolation and optimistic concurrency control.
 */
@Entity
@Table(name = "inventory_batches")
public class InventoryBatch extends AuditableEntity {

    @Column(name = "pharmacy_id", nullable = false)
    private UUID pharmacyId;

    @Column(name = "medicine_id", nullable = false)
    private UUID medicineId;

    @Column(name = "supplier_id")
    private UUID supplierId;

    @Column(name = "batch_number", nullable = false, length = 100)
    private String batchNumber;

    @Column(name = "manufacturing_date", nullable = false)
    private LocalDate manufacturingDate;

    @Column(name = "expiry_date", nullable = false)
    private LocalDate expiryDate;

    @Column(name = "purchase_price", nullable = false)
    private double purchasePrice;

    @Column(name = "mrp", nullable = false)
    private double mrp;

    @Column(name = "selling_price", nullable = false)
    private double sellingPrice;

    @Column(name = "quantity_available", nullable = false)
    private int quantityAvailable = 0;

    @Column(name = "quantity_reserved", nullable = false)
    private int quantityReserved = 0;

    @Column(name = "quantity_quarantined", nullable = false)
    private int quantityQuarantined = 0;

    @Column(name = "storage_condition", length = 100)
    private String storageCondition = "ROOM_TEMPERATURE";

    @Column(name = "status", nullable = false, length = 30)
    private String status = "ACTIVE"; // ACTIVE, QUARANTINED, RECALLED, EXPIRED, DAMAGED

    @Column(name = "rack_location", length = 50)
    private String rackLocation;

    public InventoryBatch() {
    }

    public InventoryBatch(UUID pharmacyId, UUID medicineId, UUID supplierId, String batchNumber,
                          LocalDate manufacturingDate, LocalDate expiryDate, double purchasePrice,
                          double mrp, double sellingPrice, int quantityAvailable,
                          String storageCondition, String rackLocation) {
        this.pharmacyId = pharmacyId;
        this.medicineId = medicineId;
        this.supplierId = supplierId;
        this.batchNumber = batchNumber;
        this.manufacturingDate = manufacturingDate;
        this.expiryDate = expiryDate;
        this.purchasePrice = purchasePrice;
        this.mrp = mrp;
        this.sellingPrice = sellingPrice;
        this.quantityAvailable = quantityAvailable;
        this.quantityReserved = 0;
        this.quantityQuarantined = 0;
        this.storageCondition = storageCondition != null ? storageCondition : "ROOM_TEMPERATURE";
        this.status = "ACTIVE";
        this.rackLocation = rackLocation;
    }

    public boolean isExpired() {
        return expiryDate != null && expiryDate.isBefore(LocalDate.now());
    }

    public boolean isSaleEligible() {
        return "ACTIVE".equalsIgnoreCase(status) && !isExpired() && quantityAvailable > 0;
    }

    // Getters and Setters
    public UUID getPharmacyId() {
        return pharmacyId;
    }

    public void setPharmacyId(UUID pharmacyId) {
        this.pharmacyId = pharmacyId;
    }

    public UUID getMedicineId() {
        return medicineId;
    }

    public void setMedicineId(UUID medicineId) {
        this.medicineId = medicineId;
    }

    public UUID getSupplierId() {
        return supplierId;
    }

    public void setSupplierId(UUID supplierId) {
        this.supplierId = supplierId;
    }

    public String getBatchNumber() {
        return batchNumber;
    }

    public void setBatchNumber(String batchNumber) {
        this.batchNumber = batchNumber;
    }

    public LocalDate getManufacturingDate() {
        return manufacturingDate;
    }

    public void setManufacturingDate(LocalDate manufacturingDate) {
        this.manufacturingDate = manufacturingDate;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(LocalDate expiryDate) {
        this.expiryDate = expiryDate;
    }

    public double getPurchasePrice() {
        return purchasePrice;
    }

    public void setPurchasePrice(double purchasePrice) {
        this.purchasePrice = purchasePrice;
    }

    public double getMrp() {
        return mrp;
    }

    public void setMrp(double mrp) {
        this.mrp = mrp;
    }

    public double getSellingPrice() {
        return sellingPrice;
    }

    public void setSellingPrice(double sellingPrice) {
        this.sellingPrice = sellingPrice;
    }

    public int getQuantityAvailable() {
        return quantityAvailable;
    }

    public void setQuantityAvailable(int quantityAvailable) {
        this.quantityAvailable = quantityAvailable;
    }

    public int getQuantityReserved() {
        return quantityReserved;
    }

    public void setQuantityReserved(int quantityReserved) {
        this.quantityReserved = quantityReserved;
    }

    public int getQuantityQuarantined() {
        return quantityQuarantined;
    }

    public void setQuantityQuarantined(int quantityQuarantined) {
        this.quantityQuarantined = quantityQuarantined;
    }

    public String getStorageCondition() {
        return storageCondition;
    }

    public void setStorageCondition(String storageCondition) {
        this.storageCondition = storageCondition;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getRackLocation() {
        return rackLocation;
    }

    public void setRackLocation(String rackLocation) {
        this.rackLocation = rackLocation;
    }
}
