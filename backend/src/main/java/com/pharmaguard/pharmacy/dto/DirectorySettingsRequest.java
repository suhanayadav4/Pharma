package com.pharmaguard.pharmacy.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Size;

public class DirectorySettingsRequest {

    private boolean directoryListed;
    private boolean onlineDeliveryEnabled;

    @DecimalMin(value = "-90.0")
    @DecimalMax(value = "90.0")
    private Double latitude;

    @DecimalMin(value = "-180.0")
    @DecimalMax(value = "180.0")
    private Double longitude;

    @Size(max = 255)
    private String openingHours;

    @Size(max = 255)
    private String website;

    public boolean isDirectoryListed() { return directoryListed; }
    public void setDirectoryListed(boolean directoryListed) { this.directoryListed = directoryListed; }
    public boolean isOnlineDeliveryEnabled() { return onlineDeliveryEnabled; }
    public void setOnlineDeliveryEnabled(boolean onlineDeliveryEnabled) { this.onlineDeliveryEnabled = onlineDeliveryEnabled; }
    public Double getLatitude() { return latitude; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }
    public Double getLongitude() { return longitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }
    public String getOpeningHours() { return openingHours; }
    public void setOpeningHours(String openingHours) { this.openingHours = openingHours; }
    public String getWebsite() { return website; }
    public void setWebsite(String website) { this.website = website; }
}
