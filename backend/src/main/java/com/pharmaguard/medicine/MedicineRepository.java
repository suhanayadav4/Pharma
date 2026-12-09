package com.pharmaguard.medicine;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface MedicineRepository extends JpaRepository<Medicine, UUID> {
    Optional<Medicine> findByBrandNameIgnoreCase(String brandName);
    List<Medicine> findByGenericNameIgnoreCase(String genericName);
    List<Medicine> findByBrandNameContainingIgnoreCaseOrGenericNameContainingIgnoreCase(String brand, String generic);
    List<Medicine> findByRegulatorySchedule(RegulatorySchedule schedule);
    List<Medicine> findByStatus(String status);
    List<Medicine> findByManufacturerId(UUID manufacturerId);
}
