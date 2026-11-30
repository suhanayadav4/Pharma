package com.pharmaguard.medicine;

import com.pharmaguard.common.entity.AuditableEntity;
import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name = "medicines")
public class Medicine extends AuditableEntity {

    @Column(name = "brand_name", nullable = false, length = 150)
    private String brandName;

    @Column(name = "generic_name", nullable = false, length = 200)
    private String genericName;

    @Column(name = "dosage_form", nullable = false, length = 50)
    private String dosageForm;

    @Column(name = "strength", nullable = false, length = 50)
    private String strength;

    @Column(name = "uom", length = 20)
    private String uom = "mg";

    @Column(name = "manufacturer_id")
    private UUID manufacturerId;

    @Enumerated(EnumType.STRING)
    @Column(name = "regulatory_schedule", nullable = false, length = 50)
    private RegulatorySchedule regulatorySchedule = RegulatorySchedule.OTC;

    @Column(name = "is_narcotic", nullable = false)
    private boolean isNarcotic = false;

    @Column(name = "storage_condition", length = 100)
    private String storageCondition = "ROOM_TEMPERATURE";

    @Column(name = "status", nullable = false, length = 30)
    private String status = "ACTIVE";

    public Medicine() {
    }

    public Medicine(String brandName, String genericName, String dosageForm, String strength,
                    String uom, UUID manufacturerId, RegulatorySchedule regulatorySchedule,
                    boolean isNarcotic, String storageCondition) {
        this.brandName = brandName;
        this.genericName = genericName;
        this.dosageForm = dosageForm;
        this.strength = strength;
        this.uom = uom != null ? uom : "mg";
        this.manufacturerId = manufacturerId;
        this.regulatorySchedule = regulatorySchedule != null ? regulatorySchedule : RegulatorySchedule.OTC;
        this.isNarcotic = isNarcotic;
        this.storageCondition = storageCondition != null ? storageCondition : "ROOM_TEMPERATURE";
        this.status = "ACTIVE";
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

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
