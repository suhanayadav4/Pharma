package com.pharmaguard.pharmacy;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface PharmacyRepository extends JpaRepository<Pharmacy, UUID> {
    Optional<Pharmacy> findByLicenseNumber(String licenseNumber);
    boolean existsByLicenseNumber(String licenseNumber);
    java.util.List<Pharmacy> findByDirectoryListedTrueAndStatusIgnoreCase(String status);
    java.util.List<Pharmacy> findByStatusIgnoreCaseOrderByNameAsc(String status);
    long countByStatusIgnoreCase(String status);
}
