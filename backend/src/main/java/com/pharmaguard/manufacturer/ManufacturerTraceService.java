package com.pharmaguard.manufacturer;

import com.pharmaguard.inventory.InventoryBatch;
import com.pharmaguard.inventory.InventoryBatchRepository;
import com.pharmaguard.medicine.Medicine;
import com.pharmaguard.medicine.MedicineRepository;
import com.pharmaguard.pharmacy.Pharmacy;
import com.pharmaguard.pharmacy.PharmacyRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ManufacturerTraceService {

    private final MedicineRepository medicineRepository;
    private final InventoryBatchRepository batchRepository;
    private final PharmacyRepository pharmacyRepository;

    public ManufacturerTraceService(MedicineRepository medicineRepository,
                                    InventoryBatchRepository batchRepository,
                                    PharmacyRepository pharmacyRepository) {
        this.medicineRepository = medicineRepository;
        this.batchRepository = batchRepository;
        this.pharmacyRepository = pharmacyRepository;
    }

    @Transactional(readOnly = true)
    public List<ManufacturerBatchTraceResponse> getTraceability(UUID manufacturerId) {
        List<Medicine> medicines = medicineRepository.findByManufacturerId(manufacturerId);
        if (medicines.isEmpty()) return List.of();

        Map<UUID, Medicine> medicineById = medicines.stream()
                .collect(Collectors.toMap(Medicine::getId, Function.identity()));
        List<InventoryBatch> batches = batchRepository.findByMedicineIdIn(List.copyOf(medicineById.keySet()));
        Map<UUID, Pharmacy> pharmacyById = pharmacyRepository.findAllById(
                        batches.stream().map(InventoryBatch::getPharmacyId).distinct().toList())
                .stream().collect(Collectors.toMap(Pharmacy::getId, Function.identity()));

        return batches.stream()
                .map(batch -> {
                    Medicine medicine = medicineById.get(batch.getMedicineId());
                    Pharmacy pharmacy = pharmacyById.get(batch.getPharmacyId());
                    String reason = eligibilityReason(medicine, batch);
                    return new ManufacturerBatchTraceResponse(
                            medicine.getId(), medicine.getBrandName(), medicine.getGenericName(),
                            medicine.getStrength(), medicine.getRegulatorySchedule().name(), medicine.getStatus(),
                            batch.getBatchNumber(), batch.getManufacturingDate(), batch.getExpiryDate(),
                            batch.getStatus(), reason == null,
                            !"OTC".equalsIgnoreCase(medicine.getRegulatorySchedule().name()), reason,
                            pharmacy == null ? "Unknown pharmacy" : pharmacy.getName(),
                            pharmacy == null ? "" : pharmacy.getCity(),
                            pharmacy == null ? "" : pharmacy.getState());
                })
                .sorted((a, b) -> a.expiryDate().compareTo(b.expiryDate()))
                .toList();
    }

    private String eligibilityReason(Medicine medicine, InventoryBatch batch) {
        if (!"ACTIVE".equalsIgnoreCase(medicine.getStatus())) {
            return "Medicine catalogue status: " + medicine.getStatus();
        }
        if (!"ACTIVE".equalsIgnoreCase(batch.getStatus())) {
            return "Batch status: " + batch.getStatus();
        }
        if (batch.getExpiryDate().isBefore(LocalDate.now())) {
            return "Batch is expired";
        }
        if (batch.getQuantityAvailable() <= 0) {
            return "No available stock is currently recorded";
        }
        return null;
    }
}
