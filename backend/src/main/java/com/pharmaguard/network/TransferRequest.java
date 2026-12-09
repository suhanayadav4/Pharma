package com.pharmaguard.network;

import com.pharmaguard.common.entity.AuditableEntity;
import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "transfer_requests")
public class TransferRequest extends AuditableEntity {

    @Column(name = "source_pharmacy_id", nullable = false)
    private UUID sourcePharmacyId;

    @Column(name = "destination_pharmacy_id", nullable = false)
    private UUID destinationPharmacyId;

    @Column(name = "medicine_id", nullable = false)
    private UUID medicineId;

    @Column(name = "requested_quantity", nullable = false)
    private int requestedQuantity;

    @Column(name = "approved_quantity")
    private Integer approvedQuantity;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TransferStatus status = TransferStatus.REQUESTED;

    @Column(name = "request_notes", columnDefinition = "TEXT")
    private String requestNotes;

    @Column(name = "approval_notes", columnDefinition = "TEXT")
    private String approvalNotes;

    @Column(name = "dispatch_notes", columnDefinition = "TEXT")
    private String dispatchNotes;

    @Column(name = "received_notes", columnDefinition = "TEXT")
    private String receivedNotes;

    @Column(name = "requested_by")
    private String requestedBy;

    @Column(name = "approved_by")
    private String approvedBy;

    @Column(name = "dispatched_by")
    private String dispatchedBy;

    @Column(name = "received_by")
    private String receivedBy;

    public enum TransferStatus { REQUESTED, APPROVED, REJECTED, DISPATCHED, RECEIVED, CANCELLED }

    public TransferRequest() {}

    public UUID getSourcePharmacyId() { return sourcePharmacyId; }
    public void setSourcePharmacyId(UUID sourcePharmacyId) { this.sourcePharmacyId = sourcePharmacyId; }
    public UUID getDestinationPharmacyId() { return destinationPharmacyId; }
    public void setDestinationPharmacyId(UUID destinationPharmacyId) { this.destinationPharmacyId = destinationPharmacyId; }
    public UUID getMedicineId() { return medicineId; }
    public void setMedicineId(UUID medicineId) { this.medicineId = medicineId; }
    public int getRequestedQuantity() { return requestedQuantity; }
    public void setRequestedQuantity(int requestedQuantity) { this.requestedQuantity = requestedQuantity; }
    public Integer getApprovedQuantity() { return approvedQuantity; }
    public void setApprovedQuantity(Integer approvedQuantity) { this.approvedQuantity = approvedQuantity; }
    public TransferStatus getStatus() { return status; }
    public void setStatus(TransferStatus status) { this.status = status; }
    public String getRequestNotes() { return requestNotes; }
    public void setRequestNotes(String requestNotes) { this.requestNotes = requestNotes; }
    public String getApprovalNotes() { return approvalNotes; }
    public void setApprovalNotes(String approvalNotes) { this.approvalNotes = approvalNotes; }
    public String getDispatchNotes() { return dispatchNotes; }
    public void setDispatchNotes(String dispatchNotes) { this.dispatchNotes = dispatchNotes; }
    public String getReceivedNotes() { return receivedNotes; }
    public void setReceivedNotes(String receivedNotes) { this.receivedNotes = receivedNotes; }
    public String getRequestedBy() { return requestedBy; }
    public void setRequestedBy(String requestedBy) { this.requestedBy = requestedBy; }
    public String getApprovedBy() { return approvedBy; }
    public void setApprovedBy(String approvedBy) { this.approvedBy = approvedBy; }
    public String getDispatchedBy() { return dispatchedBy; }
    public void setDispatchedBy(String dispatchedBy) { this.dispatchedBy = dispatchedBy; }
    public String getReceivedBy() { return receivedBy; }
    public void setReceivedBy(String receivedBy) { this.receivedBy = receivedBy; }
}
