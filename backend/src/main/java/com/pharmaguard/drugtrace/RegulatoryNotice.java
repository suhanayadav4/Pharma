package com.pharmaguard.drugtrace;

import com.pharmaguard.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "regulatory_notices")
public class RegulatoryNotice extends BaseEntity {

    @Column(name = "notice_number", nullable = false, unique = true, length = 100)
    private String noticeNumber;

    @Column(name = "issuing_authority", nullable = false, length = 150)
    private String issuingAuthority;

    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @Column(name = "description", nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(name = "issue_date", nullable = false)
    private LocalDate issueDate;

    @Column(name = "medicine_name", nullable = false, length = 150)
    private String medicineName;

    @Column(name = "affected_batches", nullable = false, columnDefinition = "TEXT")
    private String affectedBatches; // Comma-delimited list of batch numbers

    @Column(name = "severity", nullable = false, length = 50)
    private String severity = "HIGH"; // CRITICAL, HIGH, MEDIUM

    @Column(name = "status", nullable = false, length = 30)
    private String status = "ACTIVE";

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "created_by", length = 100)
    private String createdBy;

    public RegulatoryNotice() {
    }

    public RegulatoryNotice(String noticeNumber, String issuingAuthority, String title,
                            String description, LocalDate issueDate, String medicineName,
                            String affectedBatches, String severity, String createdBy) {
        this.noticeNumber = noticeNumber;
        this.issuingAuthority = issuingAuthority;
        this.title = title;
        this.description = description;
        this.issueDate = issueDate;
        this.medicineName = medicineName;
        this.affectedBatches = affectedBatches;
        this.severity = severity != null ? severity : "HIGH";
        this.status = "ACTIVE";
        this.createdAt = LocalDateTime.now();
        this.createdBy = createdBy;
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

    public String getAffectedBatches() {
        return affectedBatches;
    }

    public void setAffectedBatches(String affectedBatches) {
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

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }
}
