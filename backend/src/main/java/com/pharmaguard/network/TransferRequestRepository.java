package com.pharmaguard.network;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface TransferRequestRepository extends JpaRepository<TransferRequest, UUID> {
    List<TransferRequest> findBySourcePharmacyIdOrderByCreatedAtDesc(UUID sourcePharmacyId);
    List<TransferRequest> findByDestinationPharmacyIdOrderByCreatedAtDesc(UUID destinationPharmacyId);
    List<TransferRequest> findByStatus(TransferRequest.TransferStatus status);
}
