package com.pharmaguard.identity.dto;

import java.util.UUID;

public class ResolutionResponse {

    private String candidateName;
    private String resolutionStatus; // EXACT_MATCH, PROBABLE_MATCH, NEEDS_REVIEW, NEW_MEDICINE
    private double matchScore;
    private UUID matchedMedicineId;
    private String matchedBrandName;
    private String matchedGenericName;
    private String matchReason;
    private UUID reviewQueueId;

    public ResolutionResponse() {
    }

    public ResolutionResponse(String candidateName, String resolutionStatus, double matchScore,
                              UUID matchedMedicineId, String matchedBrandName, String matchedGenericName,
                              String matchReason, UUID reviewQueueId) {
        this.candidateName = candidateName;
        this.resolutionStatus = resolutionStatus;
        this.matchScore = matchScore;
        this.matchedMedicineId = matchedMedicineId;
        this.matchedBrandName = matchedBrandName;
        this.matchedGenericName = matchedGenericName;
        this.matchReason = matchReason;
        this.reviewQueueId = reviewQueueId;
    }

    // Getters and Setters
    public String getCandidateName() {
        return candidateName;
    }

    public void setCandidateName(String candidateName) {
        this.candidateName = candidateName;
    }

    public String getResolutionStatus() {
        return resolutionStatus;
    }

    public void setResolutionStatus(String resolutionStatus) {
        this.resolutionStatus = resolutionStatus;
    }

    public double getMatchScore() {
        return matchScore;
    }

    public void setMatchScore(double matchScore) {
        this.matchScore = matchScore;
    }

    public UUID getMatchedMedicineId() {
        return matchedMedicineId;
    }

    public void setMatchedMedicineId(UUID matchedMedicineId) {
        this.matchedMedicineId = matchedMedicineId;
    }

    public String getMatchedBrandName() {
        return matchedBrandName;
    }

    public void setMatchedBrandName(String matchedBrandName) {
        this.matchedBrandName = matchedBrandName;
    }

    public String getMatchedGenericName() {
        return matchedGenericName;
    }

    public void setMatchedGenericName(String matchedGenericName) {
        this.matchedGenericName = matchedGenericName;
    }

    public String getMatchReason() {
        return matchReason;
    }

    public void setMatchReason(String matchReason) {
        this.matchReason = matchReason;
    }

    public UUID getReviewQueueId() {
        return reviewQueueId;
    }

    public void setReviewQueueId(UUID reviewQueueId) {
        this.reviewQueueId = reviewQueueId;
    }
}
