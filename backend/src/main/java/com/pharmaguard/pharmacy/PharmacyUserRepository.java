package com.pharmaguard.pharmacy;

import com.pharmaguard.user.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PharmacyUserRepository extends JpaRepository<PharmacyUser, UUID> {
    List<PharmacyUser> findByUser(User user);
    List<PharmacyUser> findByUserId(UUID userId);
    List<PharmacyUser> findByPharmacyId(UUID pharmacyId);
    Optional<PharmacyUser> findByPharmacyIdAndUserId(UUID pharmacyId, UUID userId);
    Optional<PharmacyUser> findByUserIdAndIsPrimaryBranchTrue(UUID userId);
}
