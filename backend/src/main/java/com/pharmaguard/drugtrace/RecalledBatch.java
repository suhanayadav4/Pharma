package com.pharmaguard.drugtrace;

import com.pharmaguard.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "recalled_batches")
public class RecalledBatch extends BaseEntity {

    @Column(name = "notice_id", nullable = false)
    private UUID noticeId;

    @Column(name = "pharmacy_id", nullable = false)
    private UUID pharmacyId;

    @Column(name = "batch_id", nullable = false)
    private UUID batchId;

    @Column(name = "batch_number", nullable = false, length = 100)
    private String batchNumber;

    @Column(name = "recall_status", nullable = false, length = 50)
    private String recallStatus = "QUARANTINED"; // QUARANTINED, RETURNED_TO_MFG, DESTROYED

    @Column(name = "units_isolated", nullable = false)
    private int unitsIsolated;

    @Column(name = "action_taken", columnDefinition = "TEXT")
    private String actionTaken;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public RecalledBatch() {
    }

    public RecalledBatch(UUID noticeId, UUID pharmacyId, UUID batchId, String batchNumber,
                         int unitsIsolated, String actionTaken) {
        this.noticeId = noticeId;
        this.pharmacyId = pharmacyId;
        this.batchId = batchId;
        this.batchNumber = batchNumber;
        this.unitsIsolated = unitsIsolated;
        this.actionTaken = actionTaken;
        this.recallStatus = "QUARANTINED";
        this.createdAt = LocalDateTime.now();
    }

    // Getters and Setters
    public UUID getNoticeId() {
        return noticeId;
    }

    public void setNoticeId(UUID noticeId) {
        this.noticeId = noticeId;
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

    public String getBatchNumber() {
        return batchNumber;
    }

    public void setBatchNumber(String batchNumber) {
        this.batchNumber = batchNumber;
    }

    public String getRecallStatus() {
        return recallStatus;
    }

    public void setRecallStatus(String recallStatus) {
        this.recallStatus = recallStatus;
    }

    public int getUnitsIsolated() {
        return unitsIsolated;
    }

    public void setUnitsIsolated(int unitsIsolated) {
        this.unitsIsolated = unitsIsolated;
    }

    public String getActionTaken() {
        return actionTaken;
    }

    public void setActionTaken(String actionTaken) {
        this.actionTaken = actionTaken;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
