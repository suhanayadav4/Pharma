package com.pharmaguard.identity;

import com.pharmaguard.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Queue item for ambiguous medicine matches (60% to 85% similarity score)
 * requiring licensed pharmacist human-in-the-loop verification.
 */
@Entity
@Table(name = "medicine_review_queue")
public class MedicineReviewItem extends BaseEntity {

    @Column(name = "incoming_name", nullable = false, length = 150)
    private String incomingName;

    @Column(name = "incoming_generic", length = 200)
    private String incomingGeneric;

    @Column(name = "incoming_strength", length = 50)
    private String incomingStrength;

    @Column(name = "matched_medicine_id")
    private UUID matchedMedicineId;

    @Column(name = "match_score", nullable = false)
    private double matchScore;

    @Column(name = "match_reason", nullable = false, columnDefinition = "TEXT")
    private String matchReason;

    @Column(name = "status", nullable = false, length = 30)
    private String status = "PENDING"; // PENDING, APPROVED_MERGE, REJECTED_AS_NEW

    @Column(name = "reviewed_by", length = 100)
    private String reviewedBy;

    @Column(name = "reviewed_at")
    private LocalDateTime reviewedAt;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public MedicineReviewItem() {
    }

    public MedicineReviewItem(String incomingName, String incomingGeneric, String incomingStrength,
                              UUID matchedMedicineId, double matchScore, String matchReason) {
        this.incomingName = incomingName;
        this.incomingGeneric = incomingGeneric;
        this.incomingStrength = incomingStrength;
        this.matchedMedicineId = matchedMedicineId;
        this.matchScore = matchScore;
        this.matchReason = matchReason;
        this.status = "PENDING";
        this.createdAt = LocalDateTime.now();
    }

    public String getIncomingName() {
        return incomingName;
    }

    public void setIncomingName(String incomingName) {
        this.incomingName = incomingName;
    }

    public String getIncomingGeneric() {
        return incomingGeneric;
    }

    public void setIncomingGeneric(String incomingGeneric) {
        this.incomingGeneric = incomingGeneric;
    }

    public String getIncomingStrength() {
        return incomingStrength;
    }

    public void setIncomingStrength(String incomingStrength) {
        this.incomingStrength = incomingStrength;
    }

    public UUID getMatchedMedicineId() {
        return matchedMedicineId;
    }

    public void setMatchedMedicineId(UUID matchedMedicineId) {
        this.matchedMedicineId = matchedMedicineId;
    }

    public double getMatchScore() {
        return matchScore;
    }

    public void setMatchScore(double matchScore) {
        this.matchScore = matchScore;
    }

    public String getMatchReason() {
        return matchReason;
    }

    public void setMatchReason(String matchReason) {
        this.matchReason = matchReason;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getReviewedBy() {
        return reviewedBy;
    }

    public void setReviewedBy(String reviewedBy) {
        this.reviewedBy = reviewedBy;
    }

    public LocalDateTime getReviewedAt() {
        return reviewedAt;
    }

    public void setReviewedAt(LocalDateTime reviewedAt) {
        this.reviewedAt = reviewedAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
