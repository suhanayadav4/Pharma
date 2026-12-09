package com.pharmaguard.medicine;

import com.pharmaguard.common.exception.ResourceNotFoundException;
import com.pharmaguard.medicine.dto.MedicineRequest;
import com.pharmaguard.medicine.dto.MedicineResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class MedicineService {

    private final MedicineRepository medicineRepository;
    private final ManufacturerRepository manufacturerRepository;

    public MedicineService(MedicineRepository medicineRepository, ManufacturerRepository manufacturerRepository) {
        this.medicineRepository = medicineRepository;
        this.manufacturerRepository = manufacturerRepository;
    }

    @Transactional
    public MedicineResponse createMedicine(MedicineRequest request) {
        if (request.getManufacturerId() != null && !manufacturerRepository.existsById(request.getManufacturerId())) {
            throw new ResourceNotFoundException("Manufacturer", "id", request.getManufacturerId());
        }

        Medicine medicine = new Medicine(
                request.getBrandName(),
                request.getGenericName(),
                request.getDosageForm(),
                request.getStrength(),
                request.getUom(),
                request.getManufacturerId(),
                request.getRegulatorySchedule(),
                request.isNarcotic(),
                request.getStorageCondition()
        );

        medicine = medicineRepository.save(medicine);
        return mapToResponse(medicine);
    }

    @Transactional(readOnly = true)
    public MedicineResponse getMedicineById(UUID id) {
        Medicine medicine = medicineRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Medicine", "id", id));
        return mapToResponse(medicine);
    }

    @Transactional(readOnly = true)
    public List<MedicineResponse> getAllMedicines() {
        return mapToResponseList(medicineRepository.findAll());
    }

    @Transactional(readOnly = true)
    public List<MedicineResponse> searchMedicines(String query) {
        return mapToResponseList(
                medicineRepository.findByBrandNameContainingIgnoreCaseOrGenericNameContainingIgnoreCase(query, query)
        );
    }

    @Transactional(readOnly = true)
    public List<MedicineResponse> getMedicinesBySchedule(RegulatorySchedule schedule) {
        return mapToResponseList(medicineRepository.findByRegulatorySchedule(schedule));
    }

    private List<MedicineResponse> mapToResponseList(List<Medicine> medicines) {
        Set<UUID> mfgIds = medicines.stream()
                .map(Medicine::getManufacturerId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        Map<UUID, String> mfgNames = mfgIds.isEmpty()
                ? Map.of()
                : manufacturerRepository.findAllById(mfgIds).stream()
                        .collect(Collectors.toMap(Manufacturer::getId, Manufacturer::getName));

        return medicines.stream()
                .map(m -> buildResponse(m, m.getManufacturerId() != null ? mfgNames.get(m.getManufacturerId()) : null))
                .collect(Collectors.toList());
    }

    private MedicineResponse mapToResponse(Medicine m) {
        String mfgName = m.getManufacturerId() != null
                ? manufacturerRepository.findById(m.getManufacturerId()).map(Manufacturer::getName).orElse(null)
                : null;
        return buildResponse(m, mfgName);
    }

    private MedicineResponse buildResponse(Medicine m, String mfgName) {
        return new MedicineResponse(
                m.getId(),
                m.getBrandName(),
                m.getGenericName(),
                m.getDosageForm(),
                m.getStrength(),
                m.getUom(),
                m.getManufacturerId(),
                mfgName,
                m.getRegulatorySchedule(),
                m.isNarcotic(),
                m.getStorageCondition(),
                m.getStatus(),
                m.getCreatedAt()
        );
    }
}
