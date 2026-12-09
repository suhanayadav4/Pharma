package com.pharmaguard.storage;

import com.pharmaguard.common.entity.AuditableEntity;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "storage_incidents")
public class StorageIncident extends AuditableEntity {

    @Column(name = "pharmacy_id", nullable = false)
    private UUID pharmacyId;

    @Column(name = "temperature_log_id")
    private UUID temperatureLogId;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(name = "corrective_action", columnDefinition = "TEXT")
    private String correctiveAction;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Severity severity = Severity.MEDIUM;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private IncidentStatus status = IncidentStatus.OPEN;

    @Column(name = "resolved_at")
    private LocalDateTime resolvedAt;

    @Column(name = "resolved_by")
    private String resolvedBy;

    public enum Severity { LOW, MEDIUM, HIGH, CRITICAL }
    public enum IncidentStatus { OPEN, IN_PROGRESS, RESOLVED }

    public StorageIncident() {}

    public UUID getPharmacyId() { return pharmacyId; }
    public void setPharmacyId(UUID pharmacyId) { this.pharmacyId = pharmacyId; }
    public UUID getTemperatureLogId() { return temperatureLogId; }
    public void setTemperatureLogId(UUID temperatureLogId) { this.temperatureLogId = temperatureLogId; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getCorrectiveAction() { return correctiveAction; }
    public void setCorrectiveAction(String correctiveAction) { this.correctiveAction = correctiveAction; }
    public Severity getSeverity() { return severity; }
    public void setSeverity(Severity severity) { this.severity = severity; }
    public IncidentStatus getStatus() { return status; }
    public void setStatus(IncidentStatus status) { this.status = status; }
    public LocalDateTime getResolvedAt() { return resolvedAt; }
    public void setResolvedAt(LocalDateTime resolvedAt) { this.resolvedAt = resolvedAt; }
    public String getResolvedBy() { return resolvedBy; }
    public void setResolvedBy(String resolvedBy) { this.resolvedBy = resolvedBy; }
}
