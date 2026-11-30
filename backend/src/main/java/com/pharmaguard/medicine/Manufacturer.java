package com.pharmaguard.medicine;

import com.pharmaguard.common.entity.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "manufacturers")
public class Manufacturer extends AuditableEntity {

    @Column(name = "name", nullable = false, unique = true, length = 150)
    private String name;

    @Column(name = "license_no", length = 100)
    private String licenseNo;

    @Column(name = "country", length = 100)
    private String country = "India";

    public Manufacturer() {
    }

    public Manufacturer(String name, String licenseNo, String country) {
        this.name = name;
        this.licenseNo = licenseNo;
        this.country = country != null ? country : "India";
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getLicenseNo() {
        return licenseNo;
    }

    public void setLicenseNo(String licenseNo) {
        this.licenseNo = licenseNo;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }
}
