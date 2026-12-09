package com.pharmaguard.prescription;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface PrescriptionVerificationRepository extends JpaRepository<PrescriptionVerification, UUID> {
    List<PrescriptionVerification> findByPrescriptionIdOrderByVerifiedAtDesc(UUID prescriptionId);
}
