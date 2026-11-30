package com.pharmaguard.medicine.dto;

import com.pharmaguard.medicine.RegulatorySchedule;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public class MedicineRequest {

    @NotBlank(message = "Brand name is required")
    private String brandName;

    @NotBlank(message = "Generic name is required")
    private String genericName;

    @NotBlank(message = "Dosage form is required")
    private String dosageForm;

    @NotBlank(message = "Strength is required")
    private String strength;

    private String uom = "mg";

    private UUID manufacturerId;

    @NotNull(message = "Regulatory schedule is required")
    private RegulatorySchedule regulatorySchedule = RegulatorySchedule.OTC;

    private boolean isNarcotic = false;

    private String storageCondition = "ROOM_TEMPERATURE";

    public MedicineRequest() {
    }

    public MedicineRequest(String brandName, String genericName, String dosageForm,
                           String strength, String uom, UUID manufacturerId,
                           RegulatorySchedule regulatorySchedule, boolean isNarcotic, String storageCondition) {
        this.brandName = brandName;
        this.genericName = genericName;
        this.dosageForm = dosageForm;
        this.strength = strength;
        this.uom = uom != null ? uom : "mg";
        this.manufacturerId = manufacturerId;
        this.regulatorySchedule = regulatorySchedule;
        this.isNarcotic = isNarcotic;
        this.storageCondition = storageCondition;
    }

    // Getters and Setters
    public String getBrandName() {
        return brandName;
    }

    public void setBrandName(String brandName) {
        this.brandName = brandName;
    }

    public String getGenericName() {
        return genericName;
    }

    public void setGenericName(String genericName) {
        this.genericName = genericName;
    }

    public String getDosageForm() {
        return dosageForm;
    }

    public void setDosageForm(String dosageForm) {
        this.dosageForm = dosageForm;
    }

    public String getStrength() {
        return strength;
    }

    public void setStrength(String strength) {
        this.strength = strength;
    }

    public String getUom() {
        return uom;
    }

    public void setUom(String uom) {
        this.uom = uom;
    }

    public UUID getManufacturerId() {
        return manufacturerId;
    }

    public void setManufacturerId(UUID manufacturerId) {
        this.manufacturerId = manufacturerId;
    }

    public RegulatorySchedule getRegulatorySchedule() {
        return regulatorySchedule;
    }

    public void setRegulatorySchedule(RegulatorySchedule regulatorySchedule) {
        this.regulatorySchedule = regulatorySchedule;
    }

    public boolean isNarcotic() {
        return isNarcotic;
    }

    public void setNarcotic(boolean narcotic) {
        isNarcotic = narcotic;
    }

    public String getStorageCondition() {
        return storageCondition;
    }

    public void setStorageCondition(String storageCondition) {
        this.storageCondition = storageCondition;
    }
}
