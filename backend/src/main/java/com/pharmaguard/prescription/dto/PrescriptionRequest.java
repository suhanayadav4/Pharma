package com.pharmaguard.prescription.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.List;

public class PrescriptionRequest {

    @NotBlank(message = "Patient name is required")
    private String patientName;

    private String patientPhone;

    private String patientAddress;

    @NotBlank(message = "Doctor name is required")
    private String doctorName;

    @NotBlank(message = "Doctor registration number is required")
    private String doctorRegNo;

    private String doctorClinic;

    @NotNull(message = "Prescription date is required")
    private LocalDate prescriptionDate;

    private String fileUrl;

    @NotEmpty(message = "Prescription must contain at least one medicine item")
    @Valid
    private List<PrescriptionItemDto> items;

    public PrescriptionRequest() {
    }

    public PrescriptionRequest(String patientName, String patientPhone, String patientAddress,
                               String doctorName, String doctorRegNo, String doctorClinic,
                               LocalDate prescriptionDate, String fileUrl, List<PrescriptionItemDto> items) {
        this.patientName = patientName;
        this.patientPhone = patientPhone;
        this.patientAddress = patientAddress;
        this.doctorName = doctorName;
        this.doctorRegNo = doctorRegNo;
        this.doctorClinic = doctorClinic;
        this.prescriptionDate = prescriptionDate;
        this.fileUrl = fileUrl;
        this.items = items;
    }

    // Getters and Setters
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

    public List<PrescriptionItemDto> getItems() {
        return items;
    }

    public void setItems(List<PrescriptionItemDto> items) {
        this.items = items;
    }
}
