package com.pharmaguard.pharmacy.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public class PharmacyResponse {

    private UUID id;
    private String name;
    private String licenseNumber;
    private String contactEmail;
    private String contactPhone;
    private String address;
    private String city;
    private String state;
    private String postalCode;
    private String status;
    private LocalDateTime createdAt;
    private boolean directoryListed;
    private boolean onlineDeliveryEnabled;
    private String openingHours;
    private String website;
    private Double latitude;
    private Double longitude;

    public PharmacyResponse() {
    }

    public PharmacyResponse(UUID id, String name, String licenseNumber, String contactEmail,
                            String contactPhone, String address, String city, String state,
                            String postalCode, String status, LocalDateTime createdAt) {
        this.id = id;
        this.name = name;
        this.licenseNumber = licenseNumber;
        this.contactEmail = contactEmail;
        this.contactPhone = contactPhone;
        this.address = address;
        this.city = city;
        this.state = state;
        this.postalCode = postalCode;
        this.status = status;
        this.createdAt = createdAt;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getLicenseNumber() {
        return licenseNumber;
    }

    public void setLicenseNumber(String licenseNumber) {
        this.licenseNumber = licenseNumber;
    }

    public String getContactEmail() {
        return contactEmail;
    }

    public void setContactEmail(String contactEmail) {
        this.contactEmail = contactEmail;
    }

    public String getContactPhone() {
        return contactPhone;
    }

    public void setContactPhone(String contactPhone) {
        this.contactPhone = contactPhone;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public String getPostalCode() {
        return postalCode;
    }

    public void setPostalCode(String postalCode) {
        this.postalCode = postalCode;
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

    public boolean isDirectoryListed() { return directoryListed; }
    public void setDirectoryListed(boolean directoryListed) { this.directoryListed = directoryListed; }
    public boolean isOnlineDeliveryEnabled() { return onlineDeliveryEnabled; }
    public void setOnlineDeliveryEnabled(boolean onlineDeliveryEnabled) { this.onlineDeliveryEnabled = onlineDeliveryEnabled; }
    public String getOpeningHours() { return openingHours; }
    public void setOpeningHours(String openingHours) { this.openingHours = openingHours; }
    public String getWebsite() { return website; }
    public void setWebsite(String website) { this.website = website; }
    public Double getLatitude() { return latitude; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }
    public Double getLongitude() { return longitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }
}
