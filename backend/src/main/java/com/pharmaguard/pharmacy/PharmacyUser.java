package com.pharmaguard.pharmacy;

import com.pharmaguard.common.entity.BaseEntity;
import com.pharmaguard.user.User;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Maps a User to a specific Pharmacy Organization with an assigned Role.
 * Establishes the multi-tenant membership boundary.
 */
@Entity
@Table(name = "pharmacy_users")
public class PharmacyUser extends BaseEntity {

    @Column(name = "pharmacy_id", nullable = false)
    private UUID pharmacyId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "role_name", nullable = false, length = 50)
    private String roleName;

    @Column(name = "is_primary_branch", nullable = false)
    private boolean isPrimaryBranch = true;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public PharmacyUser() {
    }

    public PharmacyUser(UUID pharmacyId, User user, String roleName) {
        this.pharmacyId = pharmacyId;
        this.user = user;
        this.roleName = roleName;
        this.isPrimaryBranch = true;
        this.createdAt = LocalDateTime.now();
    }

    public UUID getPharmacyId() {
        return pharmacyId;
    }

    public void setPharmacyId(UUID pharmacyId) {
        this.pharmacyId = pharmacyId;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public String getRoleName() {
        return roleName;
    }

    public void setRoleName(String roleName) {
        this.roleName = roleName;
    }

    public boolean isPrimaryBranch() {
        return isPrimaryBranch;
    }

    public void setPrimaryBranch(boolean primaryBranch) {
        isPrimaryBranch = primaryBranch;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
