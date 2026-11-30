package com.pharmaguard.prescription.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class PrescriptionResponse {

    private UUID id;
    private UUID pharmacyId;
    private String patientName;
    private String patientPhone;
    private String patientAddress;
    private String doctorName;
    private String doctorRegNo;
    private String doctorClinic;
    private LocalDate prescriptionDate;
    private String fileUrl;
    private String status;
    private List<PrescriptionItemDto> items;
    private LocalDateTime createdAt;

    public PrescriptionResponse() {
    }

    public PrescriptionResponse(UUID id, UUID pharmacyId, String patientName, String patientPhone,
                                String patientAddress, String doctorName, String doctorRegNo,
                                String doctorClinic, LocalDate prescriptionDate, String fileUrl,
                                String status, List<PrescriptionItemDto> items, LocalDateTime createdAt) {
        this.id = id;
        this.pharmacyId = pharmacyId;
        this.patientName = patientName;
        this.patientPhone = patientPhone;
        this.patientAddress = patientAddress;
        this.doctorName = doctorName;
        this.doctorRegNo = doctorRegNo;
        this.doctorClinic = doctorClinic;
        this.prescriptionDate = prescriptionDate;
        this.fileUrl = fileUrl;
        this.status = status;
        this.items = items;
        this.createdAt = createdAt;
    }

    // Getters and Setters
    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getPharmacyId() {
        return pharmacyId;
    }

    public void setPharmacyId(UUID pharmacyId) {
        this.pharmacyId = pharmacyId;
    }

    public String getPatientName() {
        return patientName;
    }

    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }

    public String getPatientPhone() {
        return patientPhone;
    }

    public void setPatientPhone(String patientPhone) {
        this.patientPhone = patientPhone;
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

    public String getDoctorRegNo() {
        return doctorRegNo;
    }

    public void setDoctorRegNo(String doctorRegNo) {
        this.doctorRegNo = doctorRegNo;
    }

    public String getDoctorClinic() {
        return doctorClinic;
    }

    public void setDoctorClinic(String doctorClinic) {
        this.doctorClinic = doctorClinic;
    }

    public LocalDate getPrescriptionDate() {
        return prescriptionDate;
    }

    public void setPrescriptionDate(LocalDate prescriptionDate) {
        this.prescriptionDate = prescriptionDate;
    }

    public String getFileUrl() {
        return fileUrl;
    }

    public void setFileUrl(String fileUrl) {
        this.fileUrl = fileUrl;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public List<PrescriptionItemDto> getItems() {
        return items;
    }

    public void setItems(List<PrescriptionItemDto> items) {
        this.items = items;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
