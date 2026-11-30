package com.pharmaguard.prescription;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
public interface H1RegisterRepository extends JpaRepository<H1DispensingRecord, UUID> {
    List<H1DispensingRecord> findByPharmacyIdOrderByDispensingDateDesc(UUID pharmacyId);
    List<H1DispensingRecord> findByPharmacyIdAndDispensingDateBetween(UUID pharmacyId, LocalDate start, LocalDate end);
}
