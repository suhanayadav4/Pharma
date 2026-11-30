package com.pharmaguard.medicine;

import com.pharmaguard.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "medicine_aliases")
public class MedicineAlias extends BaseEntity {

    @Column(name = "medicine_id", nullable = false)
    private UUID medicineId;

    @Column(name = "alias_name", nullable = false, length = 150)
    private String aliasName;

    @Column(name = "alias_type", length = 50)
    private String aliasType = "BRAND_VARIANT";

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public MedicineAlias() {
    }

    public MedicineAlias(UUID medicineId, String aliasName, String aliasType) {
        this.medicineId = medicineId;
        this.aliasName = aliasName;
        this.aliasType = aliasType != null ? aliasType : "BRAND_VARIANT";
        this.createdAt = LocalDateTime.now();
    }

    public UUID getMedicineId() {
        return medicineId;
    }

    public void setMedicineId(UUID medicineId) {
        this.medicineId = medicineId;
    }

    public String getAliasName() {
        return aliasName;
    }

    public void setAliasName(String aliasName) {
        this.aliasName = aliasName;
    }

    public String getAliasType() {
        return aliasType;
    }

    public void setAliasType(String aliasType) {
        this.aliasType = aliasType;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
