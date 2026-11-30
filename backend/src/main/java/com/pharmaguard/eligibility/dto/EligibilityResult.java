package com.pharmaguard.eligibility.dto;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class EligibilityResult {

    private boolean eligible;
    private UUID batchId;
    private String batchNumber;
    private String medicineName;
    private String regulatorySchedule;
    private String statusReason;
    private List<String> warnings = new ArrayList<>();
    private boolean requiresPrescription;
    private boolean requiresH1Register;

    public EligibilityResult() {
    }

    public EligibilityResult(boolean eligible, UUID batchId, String batchNumber, String medicineName,
                             String regulatorySchedule, String statusReason, boolean requiresPrescription,
                             boolean requiresH1Register) {
        this.eligible = eligible;
        this.batchId = batchId;
        this.batchNumber = batchNumber;
        this.medicineName = medicineName;
        this.regulatorySchedule = regulatorySchedule;
        this.statusReason = statusReason;
        this.requiresPrescription = requiresPrescription;
        this.requiresH1Register = requiresH1Register;
    }

    public void addWarning(String warning) {
        warnings.add(warning);
    }

    public boolean isEligible() {
        return eligible;
    }

    public void setEligible(boolean eligible) {
        this.eligible = eligible;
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

    public String getMedicineName() {
        return medicineName;
    }

    public void setMedicineName(String medicineName) {
        this.medicineName = medicineName;
    }

    public String getRegulatorySchedule() {
        return regulatorySchedule;
    }

    public void setRegulatorySchedule(String regulatorySchedule) {
        this.regulatorySchedule = regulatorySchedule;
    }

    public String getStatusReason() {
        return statusReason;
    }

    public void setStatusReason(String statusReason) {
        this.statusReason = statusReason;
    }

    public List<String> getWarnings() {
        return warnings;
    }

    public void setWarnings(List<String> warnings) {
        this.warnings = warnings;
    }

    public boolean isRequiresPrescription() {
        return requiresPrescription;
    }

    public void setRequiresPrescription(boolean requiresPrescription) {
        this.requiresPrescription = requiresPrescription;
    }

    public boolean isRequiresH1Register() {
        return requiresH1Register;
    }

    public void setRequiresH1Register(boolean requiresH1Register) {
        this.requiresH1Register = requiresH1Register;
    }
}
