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

        var allCatalog = medicineService.getAllMedicines();
        assertTrue(allCatalog.size() >= 505, "Expected all 505 medicines (including migrated V3 baseline) to deserialize cleanly");
        assertTrue(allCatalog.stream().allMatch(m -> m.getManufacturerName() != null && !m.getManufacturerName().isBlank()));

        var h1Catalog = medicineService.getMedicinesBySchedule(RegulatorySchedule.SCHEDULE_H1);
        var hCatalog = medicineService.getMedicinesBySchedule(RegulatorySchedule.SCHEDULE_H);
        assertTrue(h1Catalog.size() >= 13, "Expected 1 baseline + 12 V14 Schedule H1 medicines");
        assertTrue(hCatalog.size() >= 62, "Expected 2 baseline + 60 V14 Schedule H medicines");
    }
}
