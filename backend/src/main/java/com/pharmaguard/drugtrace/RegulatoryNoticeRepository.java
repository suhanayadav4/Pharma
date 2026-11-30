package com.pharmaguard.drugtrace;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RegulatoryNoticeRepository extends JpaRepository<RegulatoryNotice, UUID> {
    Optional<RegulatoryNotice> findByNoticeNumber(String noticeNumber);
    List<RegulatoryNotice> findByStatus(String status);
    List<RegulatoryNotice> findByMedicineNameContainingIgnoreCase(String medicineName);
}
