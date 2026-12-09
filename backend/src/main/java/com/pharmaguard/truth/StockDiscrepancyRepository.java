package com.pharmaguard.truth;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface StockDiscrepancyRepository extends JpaRepository<StockDiscrepancy, UUID> {
    List<StockDiscrepancy> findBySessionId(UUID sessionId);
    List<StockDiscrepancy> findByResolutionStatus(StockDiscrepancy.ResolutionStatus status);

    @Query("SELECT COUNT(d) FROM StockDiscrepancy d WHERE d.resolutionStatus = 'UNRESOLVED' " +
           "AND d.sessionId IN (SELECT s.id FROM StockCountSession s WHERE s.pharmacyId = :pharmacyId)")
    long countUnresolvedByPharmacyId(@Param("pharmacyId") UUID pharmacyId);
}
