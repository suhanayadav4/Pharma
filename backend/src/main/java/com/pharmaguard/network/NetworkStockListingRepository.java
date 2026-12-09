package com.pharmaguard.network;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface NetworkStockListingRepository extends JpaRepository<NetworkStockListing, UUID> {
    List<NetworkStockListing> findByPharmacyIdAndActiveTrue(UUID pharmacyId);
    List<NetworkStockListing> findByMedicineIdAndActiveTrue(UUID medicineId);
    List<NetworkStockListing> findByActiveTrue();
}
