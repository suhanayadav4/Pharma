package com.pharmaguard.eligibility.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public class EligibilityCheckRequest {

    @NotNull(message = "Batch ID is required")
    private UUID batchId;

    @Min(value = 1, message = "Requested quantity must be at least 1")
    private int quantity;

    private UUID prescriptionId;

    public EligibilityCheckRequest() {
    }

    public EligibilityCheckRequest(UUID batchId, int quantity, UUID prescriptionId) {
        this.batchId = batchId;
        this.quantity = quantity;
        this.prescriptionId = prescriptionId;
    }

    public UUID getBatchId() {
        return batchId;
    }

    public void setBatchId(UUID batchId) {
        this.batchId = batchId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public UUID getPrescriptionId() {
        return prescriptionId;
    }

    public void setPrescriptionId(UUID prescriptionId) {
        this.prescriptionId = prescriptionId;
    }
}
