package com.pharmaguard.identity.dto;

import jakarta.validation.constraints.NotBlank;

import java.util.UUID;

public class ReviewDecisionRequest {

    @NotBlank(message = "Decision action is required (APPROVE_MERGE or REJECT_AS_NEW)")
    private String decision; // APPROVE_MERGE or REJECT_AS_NEW

    private UUID targetMedicineId;

    private String notes;

    public ReviewDecisionRequest() {
    }

    public ReviewDecisionRequest(String decision, UUID targetMedicineId, String notes) {
        this.decision = decision;
        this.targetMedicineId = targetMedicineId;
        this.notes = notes;
    }

    public String getDecision() {
        return decision;
    }

    public void setDecision(String decision) {
        this.decision = decision;
    }

    public UUID getTargetMedicineId() {
        return targetMedicineId;
    }

    public void setTargetMedicineId(UUID targetMedicineId) {
        this.targetMedicineId = targetMedicineId;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
