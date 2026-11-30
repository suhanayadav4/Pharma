package com.pharmaguard.identity;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface MedicineReviewItemRepository extends JpaRepository<MedicineReviewItem, UUID> {
    List<MedicineReviewItem> findByStatus(String status);
}
