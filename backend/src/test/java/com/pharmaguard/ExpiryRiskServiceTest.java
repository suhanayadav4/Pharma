package com.pharmaguard;

import com.pharmaguard.expiry.ExpiryRiskService;
import com.pharmaguard.inventory.InventoryBatchRepository;
import com.pharmaguard.pharmacy.PharmacyContextHolder;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class ExpiryRiskServiceTest {

    @Mock
    private InventoryBatchRepository batchRepository;

    @AfterEach
    void clearPharmacyContext() {
        PharmacyContextHolder.clear();
    }

    @Test
    void doesNotReadAnyPharmacyBatchesWithoutTenantContext() {
        ExpiryRiskService service = new ExpiryRiskService(batchRepository);

        assertThrows(IllegalStateException.class, () -> service.getExpiryAlerts(90));
        verifyNoInteractions(batchRepository);
    }

    @Test
    void scopesAlertsToCurrentPharmacy() {
        UUID pharmacyId = UUID.randomUUID();
        PharmacyContextHolder.setPharmacyId(pharmacyId);
        ExpiryRiskService service = new ExpiryRiskService(batchRepository);

        service.getExpiryAlerts(90);

        org.mockito.Mockito.verify(batchRepository).findByPharmacyIdAndExpiryDateBetween(
                org.mockito.ArgumentMatchers.eq(pharmacyId),
                org.mockito.ArgumentMatchers.any(),
                org.mockito.ArgumentMatchers.any());
    }
}
