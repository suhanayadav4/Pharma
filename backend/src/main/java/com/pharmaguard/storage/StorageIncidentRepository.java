package com.pharmaguard.storage;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface StorageIncidentRepository extends JpaRepository<StorageIncident, UUID> {
    List<StorageIncident> findByPharmacyIdOrderByCreatedAtDesc(UUID pharmacyId);
    List<StorageIncident> findByPharmacyIdAndStatusOrderByCreatedAtDesc(UUID pharmacyId, StorageIncident.IncidentStatus status);
}
