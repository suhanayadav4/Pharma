package com.pharmaguard.medicine.dto;

import com.pharmaguard.medicine.RegulatorySchedule;

import java.time.LocalDateTime;
import java.util.UUID;

public class MedicineResponse {

    private UUID id;
    private String brandName;
    private String genericName;
    private String dosageForm;
    private String strength;
    private String uom;
    private UUID manufacturerId;
    private String manufacturerName;
    private RegulatorySchedule regulatorySchedule;
    private boolean isNarcotic;
    private String storageCondition;
    private String status;
    private LocalDateTime createdAt;

    public MedicineResponse() {
    }

    public MedicineResponse(UUID id, String brandName, String genericName, String dosageForm,
                            String strength, String uom, UUID manufacturerId, String manufacturerName,
                            RegulatorySchedule regulatorySchedule, boolean isNarcotic,
                            String storageCondition, String status, LocalDateTime createdAt) {
        this.id = id;
        this.brandName = brandName;
        this.genericName = genericName;
        this.dosageForm = dosageForm;
        this.strength = strength;
        this.uom = uom;
        this.manufacturerId = manufacturerId;
        this.manufacturerName = manufacturerName;
        this.regulatorySchedule = regulatorySchedule;
        this.isNarcotic = isNarcotic;
        this.storageCondition = storageCondition;
        this.status = status;
        this.createdAt = createdAt;
    }

    // Getters and Setters
    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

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

    public String getManufacturerName() {
        return manufacturerName;
    }

    public void setManufacturerName(String manufacturerName) {
        this.manufacturerName = manufacturerName;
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

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
