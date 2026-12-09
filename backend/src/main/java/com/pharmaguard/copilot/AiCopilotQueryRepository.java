package com.pharmaguard.copilot;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface AiCopilotQueryRepository extends JpaRepository<AiCopilotQuery, UUID> {
    List<AiCopilotQuery> findByPharmacyIdOrderByCreatedAtDesc(UUID pharmacyId);
}
