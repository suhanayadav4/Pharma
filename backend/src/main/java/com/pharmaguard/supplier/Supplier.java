package com.pharmaguard.supplier;

import com.pharmaguard.common.entity.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.util.UUID;

/**
 * Supplier Entity (Tenant-Isolated per Pharmacy).
 */
@Entity
@Table(name = "suppliers")
public class Supplier extends AuditableEntity {

    @Column(name = "pharmacy_id", nullable = false)
    private UUID pharmacyId;

    @Column(name = "name", nullable = false, length = 150)
    private String name;

    @Column(name = "gstin", length = 50)
    private String gstin;

    @Column(name = "drug_license_no", length = 100)
    private String drugLicenseNo;

    @Column(name = "contact_person", length = 100)
    private String contactPerson;

    @Column(name = "email", length = 150)
    private String email;

    @Column(name = "phone", nullable = false, length = 30)
    private String phone;

    @Column(name = "address", columnDefinition = "TEXT")
    private String address;

    @Column(name = "credit_period_days")
    private int creditPeriodDays = 30;

    @Column(name = "status", nullable = false, length = 30)
    private String status = "ACTIVE";

    public Supplier() {
    }

    public Supplier(UUID pharmacyId, String name, String gstin, String drugLicenseNo,
                    String contactPerson, String email, String phone, String address, int creditPeriodDays) {
        this.pharmacyId = pharmacyId;
        this.name = name;
        this.gstin = gstin;
        this.drugLicenseNo = drugLicenseNo;
        this.contactPerson = contactPerson;
        this.email = email;
        this.phone = phone;
        this.address = address;
        this.creditPeriodDays = creditPeriodDays;
        this.status = "ACTIVE";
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
}
