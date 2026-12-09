package com.pharmaguard.truth;

import com.pharmaguard.common.entity.AuditableEntity;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "stock_discrepancies")
public class StockDiscrepancy extends AuditableEntity {

    @Column(name = "session_id", nullable = false)
    private UUID sessionId;

    @Column(name = "batch_id", nullable = false)
    private UUID batchId;

    @Column(name = "discrepancy_quantity", nullable = false)
    private int discrepancyQuantity;

    @Enumerated(EnumType.STRING)
    @Column(name = "resolution_status", nullable = false, length = 30)
    private ResolutionStatus resolutionStatus = ResolutionStatus.UNRESOLVED;

    @Column(name = "resolution_notes", columnDefinition = "TEXT")
    private String resolutionNotes;

    @Column(name = "resolved_by")
    private String resolvedBy;

    @Column(name = "resolved_at")
    private LocalDateTime resolvedAt;

    public enum ResolutionStatus { UNRESOLVED, RESOLVED, WRITTEN_OFF }

    public StockDiscrepancy() {}

    public UUID getSessionId() { return sessionId; }
    public void setSessionId(UUID sessionId) { this.sessionId = sessionId; }

    public UUID getBatchId() { return batchId; }
    public void setBatchId(UUID batchId) { this.batchId = batchId; }

    public int getDiscrepancyQuantity() { return discrepancyQuantity; }
    public void setDiscrepancyQuantity(int discrepancyQuantity) { this.discrepancyQuantity = discrepancyQuantity; }

    public ResolutionStatus getResolutionStatus() { return resolutionStatus; }
    public void setResolutionStatus(ResolutionStatus resolutionStatus) { this.resolutionStatus = resolutionStatus; }

    public String getResolutionNotes() { return resolutionNotes; }
    public void setResolutionNotes(String resolutionNotes) { this.resolutionNotes = resolutionNotes; }

    public String getResolvedBy() { return resolvedBy; }
    public void setResolvedBy(String resolvedBy) { this.resolvedBy = resolvedBy; }

    public LocalDateTime getResolvedAt() { return resolvedAt; }
    public void setResolvedAt(LocalDateTime resolvedAt) { this.resolvedAt = resolvedAt; }
}
