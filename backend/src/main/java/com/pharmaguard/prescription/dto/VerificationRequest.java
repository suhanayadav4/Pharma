package com.pharmaguard.prescription.dto;

import jakarta.validation.constraints.NotBlank;

public class VerificationRequest {

    @NotBlank(message = "Decision status is required (VERIFIED or REJECTED)")
    private String status; // VERIFIED, REJECTED

    private String notes;

    public VerificationRequest() {
    }

    public VerificationRequest(String status, String notes) {
        this.status = status;
        this.notes = notes;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
