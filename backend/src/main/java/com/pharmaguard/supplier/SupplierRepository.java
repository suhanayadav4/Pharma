package com.pharmaguard.supplier;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface SupplierRepository extends JpaRepository<Supplier, UUID> {
    List<Supplier> findByPharmacyId(UUID pharmacyId);
    Optional<Supplier> findByIdAndPharmacyId(UUID id, UUID pharmacyId);
    boolean existsByPharmacyIdAndNameIgnoreCase(UUID pharmacyId, String name);
}
