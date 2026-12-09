package com.pharmaguard.truth;

import com.pharmaguard.common.entity.AuditableEntity;
import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "stock_count_items")
public class StockCountItem extends AuditableEntity {

    @Column(name = "session_id", nullable = false)
    private UUID sessionId;

    @Column(name = "batch_id", nullable = false)
    private UUID batchId;

    @Column(name = "expected_quantity", nullable = false)
    private int expectedQuantity;

    @Column(name = "counted_quantity", nullable = false)
    private int countedQuantity;

    @Column(columnDefinition = "TEXT")
    private String notes;

    public StockCountItem() {}

    public int getDiscrepancy() { return countedQuantity - expectedQuantity; }

    public UUID getSessionId() { return sessionId; }
    public void setSessionId(UUID sessionId) { this.sessionId = sessionId; }

    public UUID getBatchId() { return batchId; }
    public void setBatchId(UUID batchId) { this.batchId = batchId; }

    public int getExpectedQuantity() { return expectedQuantity; }
    public void setExpectedQuantity(int expectedQuantity) { this.expectedQuantity = expectedQuantity; }

    public int getCountedQuantity() { return countedQuantity; }
    public void setCountedQuantity(int countedQuantity) { this.countedQuantity = countedQuantity; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
