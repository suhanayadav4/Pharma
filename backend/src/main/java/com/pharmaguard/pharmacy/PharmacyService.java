package com.pharmaguard.pharmacy;

import com.pharmaguard.common.exception.BusinessRuleViolationException;
import com.pharmaguard.common.exception.ResourceNotFoundException;
import com.pharmaguard.inventory.InventoryBatch;
import com.pharmaguard.inventory.InventoryBatchRepository;
import com.pharmaguard.medicine.Medicine;
import com.pharmaguard.medicine.MedicineRepository;
import com.pharmaguard.pharmacy.dto.DirectorySettingsRequest;
import com.pharmaguard.pharmacy.dto.PharmacyDirectoryResponse;
import com.pharmaguard.pharmacy.dto.PharmacyRegisterRequest;
import com.pharmaguard.pharmacy.dto.PharmacyResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class PharmacyService {

    private final PharmacyRepository pharmacyRepository;
    private final InventoryBatchRepository batchRepository;
    private final MedicineRepository medicineRepository;

    public PharmacyService(PharmacyRepository pharmacyRepository,
                           InventoryBatchRepository batchRepository,
                           MedicineRepository medicineRepository) {
        this.pharmacyRepository = pharmacyRepository;
        this.batchRepository = batchRepository;
        this.medicineRepository = medicineRepository;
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
    public PharmacyDirectoryResponse getPublicPharmacyById(UUID id) {
        Pharmacy pharmacy = pharmacyRepository.findById(id)
                .filter(p -> p.isDirectoryListed() && "ACTIVE".equalsIgnoreCase(p.getStatus()))
                .orElseThrow(() -> new ResourceNotFoundException("Public pharmacy listing", "id", id));
        return new PharmacyDirectoryResponse(
                pharmacy.getId(), pharmacy.getName(), pharmacy.getContactPhone(),
                pharmacy.getAddress(), pharmacy.getCity(), pharmacy.getState(),
                pharmacy.getLatitude(), pharmacy.getLongitude(), pharmacy.getOpeningHours(),
                pharmacy.getWebsite(), pharmacy.isOnlineDeliveryEnabled(), false, null);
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

    @Transactional
    public PharmacyResponse updateDirectorySettings(DirectorySettingsRequest request) {
        UUID pharmacyId = PharmacyContextHolder.getRequiredPharmacyId();
        Pharmacy pharmacy = pharmacyRepository.findById(pharmacyId)
                .orElseThrow(() -> new ResourceNotFoundException("Pharmacy", "id", pharmacyId));

        if (request.isDirectoryListed() && (request.getLatitude() == null || request.getLongitude() == null)) {
            throw new BusinessRuleViolationException("DIRECTORY_LOCATION_REQUIRED", "Latitude and longitude are required to list a pharmacy publicly");
        }
        if (request.isOnlineDeliveryEnabled() && !request.isDirectoryListed()) {
            throw new BusinessRuleViolationException("DIRECTORY_LISTING_REQUIRED", "Enable the public directory listing before advertising online delivery");
        }
        if ((request.getLatitude() == null) != (request.getLongitude() == null)) {
            throw new BusinessRuleViolationException("INCOMPLETE_LOCATION", "Latitude and longitude must be provided together");
        }
        String website = request.getWebsite();
        if (website != null && !website.isBlank()
                && !(website.startsWith("https://") || website.startsWith("http://"))) {
            throw new BusinessRuleViolationException("INVALID_WEBSITE", "Website must start with http:// or https://");
        }

        pharmacy.setDirectoryListed(request.isDirectoryListed());
        pharmacy.setOnlineDeliveryEnabled(request.isOnlineDeliveryEnabled());
        pharmacy.setLatitude(request.getLatitude());
        pharmacy.setLongitude(request.getLongitude());
        pharmacy.setOpeningHours(request.getOpeningHours());
        pharmacy.setWebsite(website);
        return mapToResponse(pharmacyRepository.save(pharmacy));
    }

    @Transactional(readOnly = true)
    public List<PharmacyDirectoryResponse> getDirectory(Double latitude, Double longitude, double radiusKm, String medicineQuery) {
        List<Medicine> medicines = medicineQuery == null || medicineQuery.isBlank()
                ? List.of()
                : medicineRepository.findByBrandNameContainingIgnoreCaseOrGenericNameContainingIgnoreCase(
                        medicineQuery.trim(), medicineQuery.trim()).stream()
                    .filter(medicine -> "ACTIVE".equalsIgnoreCase(medicine.getStatus()))
                    .toList();
        return getDirectory(latitude, longitude, radiusKm, medicineQuery, medicines);
    }

    @Transactional(readOnly = true)
    public List<PharmacyDirectoryResponse> getAvailability(Double latitude, Double longitude, double radiusKm, UUID medicineId) {
        Medicine medicine = medicineRepository.findById(medicineId)
                .filter(item -> "ACTIVE".equalsIgnoreCase(item.getStatus()))
                .orElseThrow(() -> new ResourceNotFoundException("Active medicine", "id", medicineId));
        return getDirectory(latitude, longitude, radiusKm, medicine.getBrandName(), List.of(medicine));
    }

    private List<PharmacyDirectoryResponse> getDirectory(
            Double latitude, Double longitude, double radiusKm, String medicineQuery, List<Medicine> medicines) {
        if ((latitude == null) != (longitude == null)) {
            throw new BusinessRuleViolationException("INCOMPLETE_LOCATION", "Latitude and longitude must be provided together");
        }
        if (latitude != null && (latitude < -90 || latitude > 90 || longitude < -180 || longitude > 180)) {
            throw new BusinessRuleViolationException("INVALID_LOCATION", "Latitude or longitude is outside the valid range");
        }
        if (radiusKm <= 0 || radiusKm > 100) {
            throw new BusinessRuleViolationException("INVALID_RADIUS", "Search radius must be greater than 0 and no more than 100 km");
        }

        List<Pharmacy> listedPharmacies = pharmacyRepository.findByDirectoryListedTrueAndStatusIgnoreCase("ACTIVE")
                .stream()
                .filter(p -> p.getLatitude() != null && p.getLongitude() != null)
                .toList();
        Set<UUID> medicineIds = medicines.stream().map(Medicine::getId).collect(Collectors.toSet());
        List<InventoryBatch> availableBatches = medicineIds.isEmpty()
                ? List.of()
                : batchRepository.findByMedicineIdInAndStatusIgnoreCaseAndExpiryDateAfterAndQuantityAvailableGreaterThan(
                        List.copyOf(medicineIds), "ACTIVE", LocalDate.now(), 0);
        Set<UUID> pharmaciesWithStock = availableBatches.stream()
                .map(InventoryBatch::getPharmacyId)
                .collect(Collectors.toSet());

        return listedPharmacies.stream()
                .map(pharmacy -> {
                    Double distance = latitude == null ? null : distanceKm(
                            latitude, longitude, pharmacy.getLatitude(), pharmacy.getLongitude());
                    return new PharmacyDirectoryResponse(
                            pharmacy.getId(), pharmacy.getName(), pharmacy.getContactPhone(),
                            pharmacy.getAddress(), pharmacy.getCity(), pharmacy.getState(),
                            pharmacy.getLatitude(), pharmacy.getLongitude(), pharmacy.getOpeningHours(),
                            pharmacy.getWebsite(), pharmacy.isOnlineDeliveryEnabled(),
                            !medicineIds.isEmpty() && pharmaciesWithStock.contains(pharmacy.getId()), distance);
                })
                .filter(pharmacy -> pharmacy.distanceKm() == null || pharmacy.distanceKm() <= radiusKm)
                .filter(pharmacy -> medicineQuery == null || medicineQuery.isBlank() || pharmacy.medicineAvailable())
                .sorted((a, b) -> {
                    if (a.distanceKm() == null) {
                        return b.distanceKm() == null ? a.name().compareToIgnoreCase(b.name()) : 1;
                    }
                    if (b.distanceKm() == null) return -1;
                    return a.distanceKm().compareTo(b.distanceKm());
                })
                .toList();
    }

    private double distanceKm(double lat1, double lon1, double lat2, double lon2) {
        double earthRadiusKm = 6371.0;
        double latitudeDistance = Math.toRadians(lat2 - lat1);
        double longitudeDistance = Math.toRadians(lon2 - lon1);
        double a = Math.sin(latitudeDistance / 2) * Math.sin(latitudeDistance / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(longitudeDistance / 2) * Math.sin(longitudeDistance / 2);
        return earthRadiusKm * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }

    private PharmacyResponse mapToResponse(Pharmacy p) {
        PharmacyResponse response = new PharmacyResponse(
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
        response.setDirectoryListed(p.isDirectoryListed());
        response.setOnlineDeliveryEnabled(p.isOnlineDeliveryEnabled());
        response.setOpeningHours(p.getOpeningHours());
        response.setWebsite(p.getWebsite());
        response.setLatitude(p.getLatitude());
        response.setLongitude(p.getLongitude());
        return response;
    }
}
