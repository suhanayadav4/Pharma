package com.pharmaguard.inventory.dto;

import com.pharmaguard.inventory.MovementType;

import java.time.LocalDateTime;
import java.util.UUID;

public class StockMovementResponse {

    private UUID id;
    private UUID pharmacyId;
    private UUID batchId;
    private UUID medicineId;
    private String medicineName;
    private MovementType movementType;
    private int quantity;
    private int previousQuantity;
    private int newQuantity;
    private String referenceType;
    private String referenceId;
    private String reason;
    private String performedBy;
    private LocalDateTime createdAt;

    public StockMovementResponse() {
    }

    public StockMovementResponse(UUID id, UUID pharmacyId, UUID batchId, UUID medicineId,
                                 String medicineName, MovementType movementType, int quantity,
                                 int previousQuantity, int newQuantity, String referenceType,
                                 String referenceId, String reason, String performedBy,
                                 LocalDateTime createdAt) {
        this.id = id;
        this.pharmacyId = pharmacyId;
        this.batchId = batchId;
        this.medicineId = medicineId;
        this.medicineName = medicineName;
        this.movementType = movementType;
        this.quantity = quantity;
        this.previousQuantity = previousQuantity;
        this.newQuantity = newQuantity;
        this.referenceType = referenceType;
        this.referenceId = referenceId;
        this.reason = reason;
        this.performedBy = performedBy;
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

    public UUID getBatchId() {
        return batchId;
    }

    public void setBatchId(UUID batchId) {
        this.batchId = batchId;
    }

    public UUID getMedicineId() {
        return medicineId;
    }

    public void setMedicineId(UUID medicineId) {
        this.medicineId = medicineId;
    }

    public String getMedicineName() {
        return medicineName;
    }

    public void setMedicineName(String medicineName) {
        this.medicineName = medicineName;
    }

    public MovementType getMovementType() {
        return movementType;
    }

    public void setMovementType(MovementType movementType) {
        this.movementType = movementType;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public int getPreviousQuantity() {
        return previousQuantity;
    }

    public void setPreviousQuantity(int previousQuantity) {
        this.previousQuantity = previousQuantity;
    }

    public int getNewQuantity() {
        return newQuantity;
    }

    public void setNewQuantity(int newQuantity) {
        this.newQuantity = newQuantity;
    }

    public String getReferenceType() {
        return referenceType;
    }

    public void setReferenceType(String referenceType) {
        this.referenceType = referenceType;
    }

    public String getReferenceId() {
        return referenceId;
    }

    public void setReferenceId(String referenceId) {
        this.referenceId = referenceId;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getPerformedBy() {
        return performedBy;
    }

    public void setPerformedBy(String performedBy) {
        this.performedBy = performedBy;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
