package com.pharmaguard.storage;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface TemperatureLogRepository extends JpaRepository<TemperatureLog, UUID> {
    List<TemperatureLog> findByPharmacyIdOrderByLoggedAtDesc(UUID pharmacyId);
    List<TemperatureLog> findByPharmacyIdAndExcursionTrueOrderByLoggedAtDesc(UUID pharmacyId);
}
