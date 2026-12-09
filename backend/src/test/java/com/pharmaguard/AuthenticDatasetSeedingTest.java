package com.pharmaguard;

import com.pharmaguard.drugtrace.DrugTraceService;
import com.pharmaguard.drugtrace.RegulatoryNoticeRepository;
import com.pharmaguard.medicine.ManufacturerRepository;
import com.pharmaguard.medicine.MedicineRepository;
import com.pharmaguard.medicine.MedicineService;
import com.pharmaguard.medicine.RegulatorySchedule;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("dev")
class AuthenticDatasetSeedingTest {

    @Autowired
    private RegulatoryNoticeRepository regulatoryNoticeRepository;

    @Autowired
    private DrugTraceService drugTraceService;

    @Autowired
    private MedicineRepository medicineRepository;

    @Autowired
    private ManufacturerRepository manufacturerRepository;

    @Autowired
    private MedicineService medicineService;

    @Test
    @DisplayName("Should seed all 325 official CDSCO NSQ and Spurious notices cleanly")
    void testCdscoNoticesSeeded() {
        long count = regulatoryNoticeRepository.count();
        assertTrue(count >= 325, "Expected at least 325 CDSCO notices, found " + count);

        var notices = drugTraceService.getAllNotices();
        assertEquals(count, notices.size());
        assertTrue(notices.stream().anyMatch(n -> "CDSCO-NSQ-OCT2026-001".equals(n.getNoticeNumber())));
        assertTrue(notices.stream().anyMatch(n -> "CDSCO-SPURIOUS-SEP2026-001".equals(n.getNoticeNumber())));
    }

    @Test
    @DisplayName("Should seed 500 curated real Indian medicines and manufacturers")
    void testIndianMedicinesSeeded() {
        long medCount = medicineRepository.count();
        long mfgCount = manufacturerRepository.count();
        assertTrue(medCount >= 505, "Expected 5 baseline + 500 curated medicines, found " + medCount);
        assertTrue(mfgCount >= 24, "Expected 3 baseline + 21 manufacturers, found " + mfgCount);

        var augmentin = medicineService.searchMedicines("Augmentin 625 Duo");
        assertFalse(augmentin.isEmpty(), "Expected Augmentin 625 Duo Tablet to be searchable");
        assertEquals("Glaxo SmithKline Pharmaceuticals Ltd", augmentin.get(0).getManufacturerName());

        var seededCatalog = medicineService.getMedicinesBySchedule(RegulatorySchedule.GENERAL_PRESCRIPTION);
        assertEquals(500, seededCatalog.size(), "Expected all 500 curated medicines to map cleanly with manufacturer names");
        assertTrue(seededCatalog.stream().allMatch(m -> m.getManufacturerName() != null && !m.getManufacturerName().isBlank()));
    }
}
