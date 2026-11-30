package com.pharmaguard.inventory.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public class BatchResponse {

    private UUID id;
    private UUID pharmacyId;
    private UUID medicineId;
    private String medicineBrandName;
    private String medicineGenericName;
    private UUID supplierId;
    private String supplierName;
    private String batchNumber;
    private LocalDate manufacturingDate;
    private LocalDate expiryDate;
    private double purchasePrice;
    private double mrp;
    private double sellingPrice;
    private int quantityAvailable;
    private int quantityReserved;
    private int quantityQuarantined;
    private String storageCondition;
    private String status;
    private String rackLocation;
    private boolean isExpired;
    private boolean isSaleEligible;
    private LocalDateTime createdAt;

    public BatchResponse() {
    }

    public BatchResponse(UUID id, UUID pharmacyId, UUID medicineId, String medicineBrandName,
                         String medicineGenericName, UUID supplierId, String supplierName,
                         String batchNumber, LocalDate manufacturingDate, LocalDate expiryDate,
                         double purchasePrice, double mrp, double sellingPrice,
                         int quantityAvailable, int quantityReserved, int quantityQuarantined,
                         String storageCondition, String status, String rackLocation,
                         boolean isExpired, boolean isSaleEligible, LocalDateTime createdAt) {
        this.id = id;
        this.pharmacyId = pharmacyId;
        this.medicineId = medicineId;
        this.medicineBrandName = medicineBrandName;
        this.medicineGenericName = medicineGenericName;
        this.supplierId = supplierId;
        this.supplierName = supplierName;
        this.batchNumber = batchNumber;
        this.manufacturingDate = manufacturingDate;
        this.expiryDate = expiryDate;
        this.purchasePrice = purchasePrice;
        this.mrp = mrp;
        this.sellingPrice = sellingPrice;
        this.quantityAvailable = quantityAvailable;
        this.quantityReserved = quantityReserved;
        this.quantityQuarantined = quantityQuarantined;
        this.storageCondition = storageCondition;
        this.status = status;
        this.rackLocation = rackLocation;
        this.isExpired = isExpired;
        this.isSaleEligible = isSaleEligible;
        this.createdAt = createdAt;
    }

    // Getters and Setters
    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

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

    public String getMedicineBrandName() {
        return medicineBrandName;
    }

    public void setMedicineBrandName(String medicineBrandName) {
        this.medicineBrandName = medicineBrandName;
    }

    public String getMedicineGenericName() {
        return medicineGenericName;
    }

    public void setMedicineGenericName(String medicineGenericName) {
        this.medicineGenericName = medicineGenericName;
    }

    public UUID getSupplierId() {
        return supplierId;
    }

    public void setSupplierId(UUID supplierId) {
        this.supplierId = supplierId;
    }

    public String getSupplierName() {
        return supplierName;
    }

    public void setSupplierName(String supplierName) {
        this.supplierName = supplierName;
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

    public boolean isExpired() {
        return isExpired;
    }

    public void setExpired(boolean expired) {
        isExpired = expired;
    }

    public boolean isSaleEligible() {
        return isSaleEligible;
    }

    public void setSaleEligible(boolean saleEligible) {
        isSaleEligible = saleEligible;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
