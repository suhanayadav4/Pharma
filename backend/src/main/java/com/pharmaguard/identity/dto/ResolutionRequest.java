package com.pharmaguard.identity.dto;

import jakarta.validation.constraints.NotBlank;

public class ResolutionRequest {

    @NotBlank(message = "Candidate medicine name is required")
    private String candidateName;

    private String candidateGeneric;

    private String candidateStrength;

    public ResolutionRequest() {
    }

    public ResolutionRequest(String candidateName, String candidateGeneric, String candidateStrength) {
        this.candidateName = candidateName;
        this.candidateGeneric = candidateGeneric;
        this.candidateStrength = candidateStrength;
    }

    public String getCandidateName() {
        return candidateName;
    }

    public void setCandidateName(String candidateName) {
        this.candidateName = candidateName;
    }

    public String getCandidateGeneric() {
        return candidateGeneric;
    }

    public void setCandidateGeneric(String candidateGeneric) {
        this.candidateGeneric = candidateGeneric;
    }

    public String getCandidateStrength() {
        return candidateStrength;
    }

    public void setCandidateStrength(String candidateStrength) {
        this.candidateStrength = candidateStrength;
    }
}
