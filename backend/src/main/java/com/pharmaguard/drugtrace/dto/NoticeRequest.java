package com.pharmaguard.drugtrace.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.List;

public class NoticeRequest {

    @NotBlank(message = "Notice number is required")
    private String noticeNumber;

    @NotBlank(message = "Issuing authority is required")
    private String issuingAuthority;

    @NotBlank(message = "Title is required")
    private String title;

    @NotBlank(message = "Description is required")
    private String description;

    @NotNull(message = "Issue date is required")
    private LocalDate issueDate;

    @NotBlank(message = "Medicine name is required")
    private String medicineName;

    @NotNull(message = "Affected batch numbers list is required")
    private List<String> affectedBatches;

    private String severity = "HIGH";

    public NoticeRequest() {
    }

    public NoticeRequest(String noticeNumber, String issuingAuthority, String title,
                         String description, LocalDate issueDate, String medicineName,
                         List<String> affectedBatches, String severity) {
        this.noticeNumber = noticeNumber;
        this.issuingAuthority = issuingAuthority;
        this.title = title;
        this.description = description;
        this.issueDate = issueDate;
        this.medicineName = medicineName;
        this.affectedBatches = affectedBatches;
        this.severity = severity;
    }

    // Getters and Setters
    public String getNoticeNumber() {
        return noticeNumber;
    }

    public void setNoticeNumber(String noticeNumber) {
        this.noticeNumber = noticeNumber;
    }

    public String getIssuingAuthority() {
        return issuingAuthority;
    }

    public void setIssuingAuthority(String issuingAuthority) {
        this.issuingAuthority = issuingAuthority;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDate getIssueDate() {
        return issueDate;
    }

    public void setIssueDate(LocalDate issueDate) {
        this.issueDate = issueDate;
    }

    public String getMedicineName() {
        return medicineName;
    }

    public void setMedicineName(String medicineName) {
        this.medicineName = medicineName;
    }

    public List<String> getAffectedBatches() {
        return affectedBatches;
    }

    public void setAffectedBatches(List<String> affectedBatches) {
        this.affectedBatches = affectedBatches;
    }

    public String getSeverity() {
        return severity;
    }

    public void setSeverity(String severity) {
        this.severity = severity;
    }
}
