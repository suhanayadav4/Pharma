package com.pharmaguard.pharmacy;

import com.pharmaguard.common.exception.BusinessRuleViolationException;
import com.pharmaguard.common.exception.ResourceNotFoundException;
import com.pharmaguard.pharmacy.dto.PharmacyRegisterRequest;
import com.pharmaguard.pharmacy.dto.PharmacyResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class PharmacyService {

    private final PharmacyRepository pharmacyRepository;

    public PharmacyService(PharmacyRepository pharmacyRepository) {
        this.pharmacyRepository = pharmacyRepository;
    }

    @Transactional
    public PharmacyResponse registerPharmacy(PharmacyRegisterRequest request) {
        if (pharmacyRepository.existsByLicenseNumber(request.getLicenseNumber())) {
            throw new BusinessRuleViolationException(
                    "LICENSE_ALREADY_EXISTS",
                    "A pharmacy already exists with drug license number: " + request.getLicenseNumber()
            );
        }

        Pharmacy pharmacy = new Pharmacy(
                request.getName(),
                request.getLicenseNumber(),
                request.getContactEmail(),
                request.getContactPhone(),
                request.getAddress(),
                request.getCity(),
                request.getState(),
                request.getPostalCode()
        );

        pharmacy = pharmacyRepository.save(pharmacy);
        return mapToResponse(pharmacy);
    }

    @Transactional(readOnly = true)
    public PharmacyResponse getPharmacyById(UUID id) {
        Pharmacy pharmacy = pharmacyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pharmacy", "id", id));
        return mapToResponse(pharmacy);
    }

    @Transactional(readOnly = true)
    public PharmacyResponse getCurrentPharmacy() {
        UUID currentId = PharmacyContextHolder.getRequiredPharmacyId();
        return getPharmacyById(currentId);
    }

    @Transactional(readOnly = true)
    public List<PharmacyResponse> getAllPharmacies() {
        return pharmacyRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private PharmacyResponse mapToResponse(Pharmacy p) {
        return new PharmacyResponse(
                p.getId(),
                p.getName(),
                p.getLicenseNumber(),
                p.getContactEmail(),
                p.getContactPhone(),
                p.getAddress(),
                p.getCity(),
                p.getState(),
                p.getPostalCode(),
                p.getStatus(),
                p.getCreatedAt()
        );
    }
}
