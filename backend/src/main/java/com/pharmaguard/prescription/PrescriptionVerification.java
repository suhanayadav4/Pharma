package com.pharmaguard.prescription;

import com.pharmaguard.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "prescription_verifications")
public class PrescriptionVerification extends BaseEntity {

    @Column(name = "prescription_id", nullable = false)
    private UUID prescriptionId;

    @Column(name = "pharmacist_id", nullable = false)
    private UUID pharmacistId;

    @Column(name = "pharmacist_name", nullable = false, length = 150)
    private String pharmacistName;

    @Column(name = "status", nullable = false, length = 50)
    private String status; // VERIFIED, REJECTED

    @Column(name = "verification_notes", columnDefinition = "TEXT")
    private String verificationNotes;

    @Column(name = "verified_at", nullable = false)
    private LocalDateTime verifiedAt = LocalDateTime.now();

    public PrescriptionVerification() {
    }

    public PrescriptionVerification(UUID prescriptionId, UUID pharmacistId, String pharmacistName,
                                    String status, String verificationNotes) {
        this.prescriptionId = prescriptionId;
        this.pharmacistId = pharmacistId;
        this.pharmacistName = pharmacistName;
        this.status = status;
        this.verificationNotes = verificationNotes;
        this.verifiedAt = LocalDateTime.now();
    }

    // Getters and Setters
    public UUID getPrescriptionId() {
        return prescriptionId;
    }

    public void setPrescriptionId(UUID prescriptionId) {
        this.prescriptionId = prescriptionId;
    }

    public UUID getPharmacistId() {
        return pharmacistId;
    }

    public void setPharmacistId(UUID pharmacistId) {
        this.pharmacistId = pharmacistId;
    }

    public String getPharmacistName() {
        return pharmacistName;
    }

    public void setPharmacistName(String pharmacistName) {
        this.pharmacistName = pharmacistName;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getVerificationNotes() {
        return verificationNotes;
    }

    public void setVerificationNotes(String verificationNotes) {
        this.verificationNotes = verificationNotes;
    }

    public LocalDateTime getVerifiedAt() {
        return verifiedAt;
    }

    public void setVerifiedAt(LocalDateTime verifiedAt) {
        this.verifiedAt = verifiedAt;
    }
}
