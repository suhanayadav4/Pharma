package com.pharmaguard.auth.dto;

import java.util.List;
import java.util.UUID;

public class UserProfileResponse {

    private UUID userId;
    private String email;
    private String fullName;
    private String phone;
    private UUID pharmacyId;
    private String pharmacyName;
    private List<String> roles;

    public UserProfileResponse() {
    }

    public UserProfileResponse(UUID userId, String email, String fullName, String phone,
                               UUID pharmacyId, String pharmacyName, List<String> roles) {
        this.userId = userId;
        this.email = email;
        this.fullName = fullName;
        this.phone = phone;
        this.pharmacyId = pharmacyId;
        this.pharmacyName = pharmacyName;
        this.roles = roles;
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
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

    public String getPharmacyName() {
        return pharmacyName;
    }

    public void setPharmacyName(String pharmacyName) {
        this.pharmacyName = pharmacyName;
    }

    public List<String> getRoles() {
        return roles;
    }

    public void setRoles(List<String> roles) {
        this.roles = roles;
    }
}
