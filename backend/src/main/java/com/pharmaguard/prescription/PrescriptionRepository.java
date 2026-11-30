package com.pharmaguard.prescription;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PrescriptionRepository extends JpaRepository<Prescription, UUID> {
    List<Prescription> findByPharmacyIdOrderByPrescriptionDateDesc(UUID pharmacyId);
    List<Prescription> findByPharmacyIdAndStatus(UUID pharmacyId, String status);
    Optional<Prescription> findByIdAndPharmacyId(UUID id, UUID pharmacyId);
}
