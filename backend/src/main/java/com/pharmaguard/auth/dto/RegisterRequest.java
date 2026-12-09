package com.pharmaguard.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.UUID;

public class RegisterRequest {

    @NotBlank(message = "Email is required")
    @Email(message = "Valid email is required")
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 6, message = "Password must be at least 6 characters")
    private String password;

    @NotBlank(message = "Full name is required")
    private String fullName;

    private String phone;

    private UUID pharmacyId;

    private String roleName;
    private String companyName;
    private String manufacturerLicense;
    private String pharmacistLicense;
    private String pharmacyName;
    private String pharmacyLicenseNumber;
    private String pharmacyAddress;
    private String pharmacyCity;
    private String pharmacyState;
    private String pharmacyPostalCode;
    private String pharmacistCouncil;
    private String pharmacistQualification;
    private LocalDate pharmacistLicenseExpiry;
    private String manufacturerLicenseIssuer;
    private LocalDate manufacturerLicenseExpiry;
    private String manufacturerAddress;
    private String manufacturerCity;
    private String manufacturerState;
    private String manufacturerPostalCode;
    private String manufacturerCountry;
    private String representativeName;
    private String representativeTitle;

    public RegisterRequest() {
    }

    public RegisterRequest(String email, String password, String fullName, String phone, UUID pharmacyId, String roleName) {
        this.email = email;
        this.password = password;
        this.fullName = fullName;
        this.phone = phone;
        this.pharmacyId = pharmacyId;
        this.roleName = roleName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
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

    public UUID getPharmacyId() {
        return pharmacyId;
    }

    public void setPharmacyId(UUID pharmacyId) {
        this.pharmacyId = pharmacyId;
    }

    public String getRoleName() {
        return roleName;
    }

    public void setRoleName(String roleName) {
        this.roleName = roleName;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getManufacturerLicense() {
        return manufacturerLicense;
    }

    public void setManufacturerLicense(String manufacturerLicense) {
        this.manufacturerLicense = manufacturerLicense;
    }

    public String getPharmacistLicense() {
        return pharmacistLicense;
    }

    public void setPharmacistLicense(String pharmacistLicense) {
        this.pharmacistLicense = pharmacistLicense;
    }

    public String getPharmacyName() { return pharmacyName; }
    public void setPharmacyName(String value) { pharmacyName = value; }
    public String getPharmacyLicenseNumber() { return pharmacyLicenseNumber; }
    public void setPharmacyLicenseNumber(String value) { pharmacyLicenseNumber = value; }
    public String getPharmacyAddress() { return pharmacyAddress; }
    public void setPharmacyAddress(String value) { pharmacyAddress = value; }
    public String getPharmacyCity() { return pharmacyCity; }
    public void setPharmacyCity(String value) { pharmacyCity = value; }
    public String getPharmacyState() { return pharmacyState; }
    public void setPharmacyState(String value) { pharmacyState = value; }
    public String getPharmacyPostalCode() { return pharmacyPostalCode; }
    public void setPharmacyPostalCode(String value) { pharmacyPostalCode = value; }
    public String getPharmacistCouncil() { return pharmacistCouncil; }
    public void setPharmacistCouncil(String value) { pharmacistCouncil = value; }
    public String getPharmacistQualification() { return pharmacistQualification; }
    public void setPharmacistQualification(String value) { pharmacistQualification = value; }
    public LocalDate getPharmacistLicenseExpiry() { return pharmacistLicenseExpiry; }
    public void setPharmacistLicenseExpiry(LocalDate value) { pharmacistLicenseExpiry = value; }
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
}
