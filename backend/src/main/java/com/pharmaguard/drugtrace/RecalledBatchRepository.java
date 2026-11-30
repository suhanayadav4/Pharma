package com.pharmaguard.drugtrace;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RecalledBatchRepository extends JpaRepository<RecalledBatch, UUID> {
    List<RecalledBatch> findByPharmacyId(UUID pharmacyId);
    List<RecalledBatch> findByNoticeId(UUID noticeId);
    Optional<RecalledBatch> findByPharmacyIdAndBatchId(UUID pharmacyId, UUID batchId);
    boolean existsByPharmacyIdAndBatchNumber(UUID pharmacyId, String batchNumber);
}
