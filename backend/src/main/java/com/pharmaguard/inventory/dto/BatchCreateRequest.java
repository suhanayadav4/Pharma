package com.pharmaguard.inventory.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.UUID;

public class BatchCreateRequest {

    @NotNull(message = "Medicine ID is required")
    private UUID medicineId;

    private UUID supplierId;

    @NotBlank(message = "Batch number is required")
    private String batchNumber;

    @NotNull(message = "Manufacturing date is required")
    private LocalDate manufacturingDate;

    @NotNull(message = "Expiry date is required")
    @Future(message = "Expiry date must be in the future")
    private LocalDate expiryDate;

    @Min(value = 0, message = "Purchase price must be positive")
    private double purchasePrice;

    @Min(value = 0, message = "MRP must be positive")
    private double mrp;

    @Min(value = 0, message = "Selling price must be positive")
    private double sellingPrice;

    @Min(value = 1, message = "Quantity must be at least 1")
    private int quantity;

    private String storageCondition = "ROOM_TEMPERATURE";

    private String rackLocation;

    public BatchCreateRequest() {
    }

    public BatchCreateRequest(UUID medicineId, UUID supplierId, String batchNumber,
                              LocalDate manufacturingDate, LocalDate expiryDate,
                              double purchasePrice, double mrp, double sellingPrice,
                              int quantity, String storageCondition, String rackLocation) {
        this.medicineId = medicineId;
        this.supplierId = supplierId;
        this.batchNumber = batchNumber;
        this.manufacturingDate = manufacturingDate;
        this.expiryDate = expiryDate;
        this.purchasePrice = purchasePrice;
        this.mrp = mrp;
        this.sellingPrice = sellingPrice;
        this.quantity = quantity;
        this.storageCondition = storageCondition;
        this.rackLocation = rackLocation;
    }

    // Getters and Setters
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

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public String getStorageCondition() {
        return storageCondition;
    }

    public void setStorageCondition(String storageCondition) {
        this.storageCondition = storageCondition;
    }

    public String getRackLocation() {
        return rackLocation;
    }

    public void setRackLocation(String rackLocation) {
        this.rackLocation = rackLocation;
    }
}
