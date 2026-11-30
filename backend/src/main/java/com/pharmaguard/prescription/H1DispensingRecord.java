package com.pharmaguard.prescription;

import com.pharmaguard.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Schedule H1 Dispensing Register Entry.
 * Statutory compliance mandate under Indian Drugs and Cosmetics Rules, 1945.
 */
@Entity
@Table(name = "h1_dispensing_register")
public class H1DispensingRecord extends BaseEntity {

    @Column(name = "pharmacy_id", nullable = false)
    private UUID pharmacyId;

    @Column(name = "prescription_id", nullable = false)
    private UUID prescriptionId;

    @Column(name = "medicine_id", nullable = false)
    private UUID medicineId;

    @Column(name = "batch_id", nullable = false)
    private UUID batchId;

    @Column(name = "patient_name", nullable = false, length = 150)
    private String patientName;

    @Column(name = "patient_address", nullable = false, columnDefinition = "TEXT")
    private String patientAddress;

    @Column(name = "doctor_name", nullable = false, length = 150)
    private String doctorName;

    @Column(name = "doctor_address", nullable = false, columnDefinition = "TEXT")
    private String doctorAddress;

    @Column(name = "drug_name", nullable = false, length = 150)
    private String drugName;

    @Column(name = "batch_number", nullable = false, length = 100)
    private String batchNumber;

    @Column(name = "quantity", nullable = false)
    private int quantity;

    @Column(name = "dispensing_date", nullable = false)
    private LocalDate dispensingDate;

    @Column(name = "dispensed_by", nullable = false, length = 100)
    private String dispensedBy;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public H1DispensingRecord() {
    }

    public H1DispensingRecord(UUID pharmacyId, UUID prescriptionId, UUID medicineId, UUID batchId,
                              String patientName, String patientAddress, String doctorName,
                              String doctorAddress, String drugName, String batchNumber,
                              int quantity, LocalDate dispensingDate, String dispensedBy) {
        this.pharmacyId = pharmacyId;
        this.prescriptionId = prescriptionId;
        this.medicineId = medicineId;
        this.batchId = batchId;
        this.patientName = patientName;
        this.patientAddress = patientAddress;
        this.doctorName = doctorName;
        this.doctorAddress = doctorAddress;
        this.drugName = drugName;
        this.batchNumber = batchNumber;
        this.quantity = quantity;
        this.dispensingDate = dispensingDate;
        this.dispensedBy = dispensedBy;
        this.createdAt = LocalDateTime.now();
    }

    // Getters and Setters
    public UUID getPharmacyId() {
        return pharmacyId;
    }

    public void setPharmacyId(UUID pharmacyId) {
        this.pharmacyId = pharmacyId;
    }

    public UUID getPrescriptionId() {
        return prescriptionId;
    }

    public void setPrescriptionId(UUID prescriptionId) {
        this.prescriptionId = prescriptionId;
    }

    public UUID getMedicineId() {
        return medicineId;
    }

    public void setMedicineId(UUID medicineId) {
        this.medicineId = medicineId;
    }

    public UUID getBatchId() {
        return batchId;
    }

    public void setBatchId(UUID batchId) {
        this.batchId = batchId;
    }

    public String getPatientName() {
        return patientName;
    }

    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }

    public String getPatientAddress() {
        return patientAddress;
    }

    public void setPatientAddress(String patientAddress) {
        this.patientAddress = patientAddress;
    }

    public String getDoctorName() {
        return doctorName;
    }

    public void setDoctorName(String doctorName) {
        this.doctorName = doctorName;
    }

    public String getDoctorAddress() {
        return doctorAddress;
    }

    public void setDoctorAddress(String doctorAddress) {
        this.doctorAddress = doctorAddress;
    }

    public String getDrugName() {
        return drugName;
    }

    public void setDrugName(String drugName) {
        this.drugName = drugName;
    }

    public String getBatchNumber() {
        return batchNumber;
    }

    public void setBatchNumber(String batchNumber) {
        this.batchNumber = batchNumber;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public LocalDate getDispensingDate() {
        return dispensingDate;
    }

    public void setDispensingDate(LocalDate dispensingDate) {
        this.dispensingDate = dispensingDate;
    }

    public String getDispensedBy() {
        return dispensedBy;
    }

    public void setDispensedBy(String dispensedBy) {
        this.dispensedBy = dispensedBy;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
