package com.pharmaguard.drugtrace.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class NoticeResponse {

    private UUID id;
    private String noticeNumber;
    private String issuingAuthority;
    private String title;
    private String description;
    private LocalDate issueDate;
    private String medicineName;
    private List<String> affectedBatches;
    private String severity;
    private String status;
    private int matchedBatchesCount;
    private LocalDateTime createdAt;

    public NoticeResponse() {
    }

    public NoticeResponse(UUID id, String noticeNumber, String issuingAuthority, String title,
                          String description, LocalDate issueDate, String medicineName,
                          List<String> affectedBatches, String severity, String status,
                          int matchedBatchesCount, LocalDateTime createdAt) {
        this.id = id;
        this.noticeNumber = noticeNumber;
        this.issuingAuthority = issuingAuthority;
        this.title = title;
        this.description = description;
        this.issueDate = issueDate;
        this.medicineName = medicineName;
        this.affectedBatches = affectedBatches;
        this.severity = severity;
        this.status = status;
        this.matchedBatchesCount = matchedBatchesCount;
        this.createdAt = createdAt;
    }

    // Getters and Setters
    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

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

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getMatchedBatchesCount() {
        return matchedBatchesCount;
    }

    public void setMatchedBatchesCount(int matchedBatchesCount) {
        this.matchedBatchesCount = matchedBatchesCount;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
