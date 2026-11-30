package com.pharmaguard.prescription.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public class PrescriptionItemDto {

    @NotNull(message = "Medicine ID is required")
    private UUID medicineId;

    @NotBlank(message = "Dosage instructions are required")
    private String dosageInstructions;

    @Min(value = 1, message = "Prescribed quantity must be at least 1")
    private int quantityPrescribed;

    public PrescriptionItemDto() {
    }

    public PrescriptionItemDto(UUID medicineId, String dosageInstructions, int quantityPrescribed) {
        this.medicineId = medicineId;
        this.dosageInstructions = dosageInstructions;
        this.quantityPrescribed = quantityPrescribed;
    }

    public UUID getMedicineId() {
        return medicineId;
    }

    public void setMedicineId(UUID medicineId) {
        this.medicineId = medicineId;
    }

    public String getDosageInstructions() {
        return dosageInstructions;
    }

    public void setDosageInstructions(String dosageInstructions) {
        this.dosageInstructions = dosageInstructions;
    }

    public int getQuantityPrescribed() {
        return quantityPrescribed;
    }

    public void setQuantityPrescribed(int quantityPrescribed) {
        this.quantityPrescribed = quantityPrescribed;
    }
}
