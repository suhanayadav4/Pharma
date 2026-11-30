package com.pharmaguard.purchase;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PurchaseRepository extends JpaRepository<Purchase, UUID> {
    List<Purchase> findByPharmacyIdOrderByInvoiceDateDesc(UUID pharmacyId);
    Optional<Purchase> findByIdAndPharmacyId(UUID id, UUID pharmacyId);
    boolean existsByPharmacyIdAndInvoiceNumber(UUID pharmacyId, String invoiceNumber);
}
