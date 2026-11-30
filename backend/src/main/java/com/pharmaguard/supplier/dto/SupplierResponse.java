package com.pharmaguard.supplier.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public class SupplierResponse {

    private UUID id;
    private UUID pharmacyId;
    private String name;
    private String gstin;
    private String drugLicenseNo;
    private String contactPerson;
    private String email;
    private String phone;
    private String address;
    private int creditPeriodDays;
    private String status;
    private LocalDateTime createdAt;

    public SupplierResponse() {
    }

    public SupplierResponse(UUID id, UUID pharmacyId, String name, String gstin,
                            String drugLicenseNo, String contactPerson, String email,
                            String phone, String address, int creditPeriodDays,
                            String status, LocalDateTime createdAt) {
        this.id = id;
        this.pharmacyId = pharmacyId;
        this.name = name;
        this.gstin = gstin;
        this.drugLicenseNo = drugLicenseNo;
        this.contactPerson = contactPerson;
        this.email = email;
        this.phone = phone;
        this.address = address;
        this.creditPeriodDays = creditPeriodDays;
        this.status = status;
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

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getGstin() {
        return gstin;
    }

    public void setGstin(String gstin) {
        this.gstin = gstin;
    }

    public String getDrugLicenseNo() {
        return drugLicenseNo;
    }

    public void setDrugLicenseNo(String drugLicenseNo) {
        this.drugLicenseNo = drugLicenseNo;
    }

    public String getContactPerson() {
        return contactPerson;
    }

    public void setContactPerson(String contactPerson) {
        this.contactPerson = contactPerson;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public int getCreditPeriodDays() {
        return creditPeriodDays;
    }

    public void setCreditPeriodDays(int creditPeriodDays) {
        this.creditPeriodDays = creditPeriodDays;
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
}
