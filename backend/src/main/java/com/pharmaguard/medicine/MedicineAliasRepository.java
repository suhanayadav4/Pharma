package com.pharmaguard.medicine;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface MedicineAliasRepository extends JpaRepository<MedicineAlias, UUID> {
    List<MedicineAlias> findByMedicineId(UUID medicineId);
    Optional<MedicineAlias> findByAliasNameIgnoreCase(String aliasName);
}
