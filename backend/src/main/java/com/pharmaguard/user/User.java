package com.pharmaguard.user;

import com.pharmaguard.common.entity.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Platform User Entity.
 */
@Entity
@Table(name = "users")
public class User extends AuditableEntity {

    @Column(name = "email", nullable = false, unique = true, length = 150)
    private String email;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Column(name = "full_name", nullable = false, length = 150)
    private String fullName;

    @Column(name = "phone", length = 30)
    private String phone;

    @Column(name = "active", nullable = false)
    private boolean active = true;

    @Column(name = "global_role", length = 50)
    private String globalRole;

    @Column(name = "manufacturer_id")
    private UUID manufacturerId;

    @Column(name = "pending_pharmacy_id")
    private UUID pendingPharmacyId;

    @Column(name = "pharmacist_license", length = 100)
    private String pharmacistLicense;

    @Column(name = "pending_pharmacy_name", length = 150)
    private String pendingPharmacyName;

    @Column(name = "pending_pharmacy_license", length = 100)
    private String pendingPharmacyLicense;

    @Column(name = "pending_pharmacy_address", length = 255)
    private String pendingPharmacyAddress;

    @Column(name = "pending_pharmacy_city", length = 100)
    private String pendingPharmacyCity;

    @Column(name = "pending_pharmacy_state", length = 100)
    private String pendingPharmacyState;

    @Column(name = "pending_pharmacy_postal_code", length = 20)
    private String pendingPharmacyPostalCode;

    @Column(name = "pharmacist_council", length = 150)
    private String pharmacistCouncil;

    @Column(name = "pharmacist_qualification", length = 100)
    private String pharmacistQualification;

    @Column(name = "pharmacist_license_expiry")
    private LocalDate pharmacistLicenseExpiry;

    @Column(name = "manufacturer_company_name", length = 150)
    private String manufacturerCompanyName;

    @Column(name = "manufacturer_license_no", length = 100)
    private String manufacturerLicenseNo;

    @Column(name = "manufacturer_license_issuer", length = 150)
    private String manufacturerLicenseIssuer;

    @Column(name = "manufacturer_license_expiry")
    private LocalDate manufacturerLicenseExpiry;

    @Column(name = "manufacturer_address", length = 255)
    private String manufacturerAddress;

    @Column(name = "manufacturer_city", length = 100)
    private String manufacturerCity;

    @Column(name = "manufacturer_state", length = 100)
    private String manufacturerState;

    @Column(name = "manufacturer_postal_code", length = 20)
    private String manufacturerPostalCode;

    @Column(name = "manufacturer_country", length = 100)
    private String manufacturerCountry;

    @Column(name = "representative_name", length = 150)
    private String representativeName;

    @Column(name = "representative_title", length = 100)
    private String representativeTitle;

    @Column(name = "license_document_key", length = 100)
    private String licenseDocumentKey;

    public User() {
    }

    public User(String email, String passwordHash, String fullName, String phone) {
        this.email = email;
        this.passwordHash = passwordHash;
        this.fullName = fullName;
        this.phone = phone;
        this.active = true;
    }

    // Getters and Setters
    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public String getGlobalRole() {
        return globalRole;
    }

    public void setGlobalRole(String globalRole) {
        this.globalRole = globalRole;
    }

    public UUID getManufacturerId() {
        return manufacturerId;
    }

    public void setManufacturerId(UUID manufacturerId) {
        this.manufacturerId = manufacturerId;
    }

    public UUID getPendingPharmacyId() {
        return pendingPharmacyId;
    }

    public void setPendingPharmacyId(UUID pendingPharmacyId) {
        this.pendingPharmacyId = pendingPharmacyId;
    }

    public String getPharmacistLicense() {
        return pharmacistLicense;
    }

    public void setPharmacistLicense(String pharmacistLicense) {
        this.pharmacistLicense = pharmacistLicense;
    }

    public String getPendingPharmacyName() { return pendingPharmacyName; }
    public void setPendingPharmacyName(String value) { pendingPharmacyName = value; }
    public String getPendingPharmacyLicense() { return pendingPharmacyLicense; }
    public void setPendingPharmacyLicense(String value) { pendingPharmacyLicense = value; }
    public String getPendingPharmacyAddress() { return pendingPharmacyAddress; }
    public void setPendingPharmacyAddress(String value) { pendingPharmacyAddress = value; }
    public String getPendingPharmacyCity() { return pendingPharmacyCity; }
    public void setPendingPharmacyCity(String value) { pendingPharmacyCity = value; }
    public String getPendingPharmacyState() { return pendingPharmacyState; }
    public void setPendingPharmacyState(String value) { pendingPharmacyState = value; }
    public String getPendingPharmacyPostalCode() { return pendingPharmacyPostalCode; }
    public void setPendingPharmacyPostalCode(String value) { pendingPharmacyPostalCode = value; }
    public String getPharmacistCouncil() { return pharmacistCouncil; }
    public void setPharmacistCouncil(String value) { pharmacistCouncil = value; }
    public String getPharmacistQualification() { return pharmacistQualification; }
    public void setPharmacistQualification(String value) { pharmacistQualification = value; }
    public LocalDate getPharmacistLicenseExpiry() { return pharmacistLicenseExpiry; }
    public void setPharmacistLicenseExpiry(LocalDate value) { pharmacistLicenseExpiry = value; }
    public String getManufacturerCompanyName() { return manufacturerCompanyName; }
    public void setManufacturerCompanyName(String value) { manufacturerCompanyName = value; }
    public String getManufacturerLicenseNo() { return manufacturerLicenseNo; }
    public void setManufacturerLicenseNo(String value) { manufacturerLicenseNo = value; }
    public String getManufacturerLicenseIssuer() { return manufacturerLicenseIssuer; }
    public void setManufacturerLicenseIssuer(String value) { manufacturerLicenseIssuer = value; }
    public LocalDate getManufacturerLicenseExpiry() { return manufacturerLicenseExpiry; }
    public void setManufacturerLicenseExpiry(LocalDate value) { manufacturerLicenseExpiry = value; }
    public String getManufacturerAddress() { return manufacturerAddress; }
    public void setManufacturerAddress(String value) { manufacturerAddress = value; }
    public String getManufacturerCity() { return manufacturerCity; }
    public void setManufacturerCity(String value) { manufacturerCity = value; }
    public String getManufacturerState() { return manufacturerState; }
    public void setManufacturerState(String value) { manufacturerState = value; }
    public String getManufacturerPostalCode() { return manufacturerPostalCode; }
    public void setManufacturerPostalCode(String value) { manufacturerPostalCode = value; }
    public String getManufacturerCountry() { return manufacturerCountry; }
    public void setManufacturerCountry(String value) { manufacturerCountry = value; }
    public String getRepresentativeName() { return representativeName; }
    public void setRepresentativeName(String value) { representativeName = value; }
    public String getRepresentativeTitle() { return representativeTitle; }
    public void setRepresentativeTitle(String value) { representativeTitle = value; }
    public String getLicenseDocumentKey() { return licenseDocumentKey; }
    public void setLicenseDocumentKey(String value) { licenseDocumentKey = value; }
}
