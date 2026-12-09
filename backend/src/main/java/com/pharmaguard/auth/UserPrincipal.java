package com.pharmaguard.auth;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.UUID;

/**
 * Spring Security Principal representing an authenticated user in a pharmacy tenant context.
 */
public class UserPrincipal implements UserDetails {

    private final UUID id;
    private final String email;
    private final String password;
    private final String fullName;
    private final UUID pharmacyId;
    private final UUID manufacturerId;
    private final Collection<? extends GrantedAuthority> authorities;
    private final boolean active;

    public UserPrincipal(UUID id, String email, String password, String fullName,
                         UUID pharmacyId, Collection<? extends GrantedAuthority> authorities, boolean active) {
        this(id, email, password, fullName, pharmacyId, null, authorities, active);
    }

    public UserPrincipal(UUID id, String email, String password, String fullName, UUID pharmacyId,
                         UUID manufacturerId, Collection<? extends GrantedAuthority> authorities, boolean active) {
        this.id = id;
        this.email = email;
        this.password = password;
        this.fullName = fullName;
        this.pharmacyId = pharmacyId;
        this.manufacturerId = manufacturerId;
        this.authorities = authorities;
        this.active = active;
    }

    public UUID getId() {
        return id;
    }

    public UUID getPharmacyId() {
        return pharmacyId;
    }

    public UUID getManufacturerId() {
        return manufacturerId;
    }

    public String getFullName() {
        return fullName;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return active;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return active;
    }
}
