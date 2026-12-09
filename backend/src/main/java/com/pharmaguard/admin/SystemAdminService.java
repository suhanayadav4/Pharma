package com.pharmaguard.admin;

import com.pharmaguard.auth.LicenseDocumentStorageService;
import com.pharmaguard.common.exception.BusinessRuleViolationException;
import com.pharmaguard.common.exception.ResourceNotFoundException;
import com.pharmaguard.drugtrace.RegulatoryNoticeRepository;
import com.pharmaguard.inventory.InventoryBatchRepository;
import com.pharmaguard.medicine.Manufacturer;
import com.pharmaguard.medicine.ManufacturerRepository;
import com.pharmaguard.medicine.MedicineRepository;
import com.pharmaguard.pharmacy.Pharmacy;
import com.pharmaguard.pharmacy.PharmacyRepository;
import com.pharmaguard.pharmacy.PharmacyUser;
import com.pharmaguard.pharmacy.PharmacyUserRepository;
import com.pharmaguard.system.SystemStatusService;
import com.pharmaguard.user.User;
import com.pharmaguard.user.UserRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class SystemAdminService {

    private final PharmacyRepository pharmacyRepository;
    private final UserRepository userRepository;
    private final MedicineRepository medicineRepository;
    private final InventoryBatchRepository batchRepository;
    private final RegulatoryNoticeRepository noticeRepository;
    private final ManufacturerRepository manufacturerRepository;
    private final SystemStatusService systemStatusService;
    private final JdbcTemplate jdbcTemplate;
    private final PharmacyUserRepository pharmacyUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final LicenseDocumentStorageService licenseDocumentStorage;

    public SystemAdminService(PharmacyRepository pharmacyRepository,
                              UserRepository userRepository,
                              MedicineRepository medicineRepository,
                              InventoryBatchRepository batchRepository,
                              RegulatoryNoticeRepository noticeRepository,
                              ManufacturerRepository manufacturerRepository,
                              SystemStatusService systemStatusService,
                              JdbcTemplate jdbcTemplate,
                              PharmacyUserRepository pharmacyUserRepository,
                              PasswordEncoder passwordEncoder,
                              LicenseDocumentStorageService licenseDocumentStorage) {
        this.pharmacyRepository = pharmacyRepository;
        this.userRepository = userRepository;
        this.medicineRepository = medicineRepository;
        this.batchRepository = batchRepository;
        this.noticeRepository = noticeRepository;
        this.manufacturerRepository = manufacturerRepository;
        this.systemStatusService = systemStatusService;
        this.jdbcTemplate = jdbcTemplate;
        this.pharmacyUserRepository = pharmacyUserRepository;
        this.passwordEncoder = passwordEncoder;
        this.licenseDocumentStorage = licenseDocumentStorage;
    }

    @Transactional(readOnly = true)
    public AdminOverviewResponse getOverview() {
        return new AdminOverviewResponse(
                systemStatusService.getQuickHealth().getStatus(),
                pharmacyRepository.countByStatusIgnoreCase("ACTIVE"),
                userRepository.count(),
                medicineRepository.count(),
                batchRepository.count(),
                batchRepository.countByStatusIgnoreCase("RECALLED") + batchRepository.countByStatusIgnoreCase("QUARANTINED"),
                noticeRepository.count(),
                userRepository.countByGlobalRole("ROLE_MANUFACTURER_PENDING")
        );
    }

    @Transactional(readOnly = true)
    public List<AdminPharmacyResponse> getPharmacies() {
        return pharmacyRepository.findAll().stream()
                .map(pharmacy -> new AdminPharmacyResponse(
                        pharmacy.getId(), pharmacy.getName(), pharmacy.getCity(), pharmacy.getState(), pharmacy.getStatus()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AdminUserResponse> getUsers() {
        return userRepository.findAll().stream()
                .map(this::toAdminUserResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public LicenseDocumentStorageService.StoredLicenseDocument getLicenseDocument(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
        if (user.getLicenseDocumentKey() == null || user.getLicenseDocumentKey().isBlank()) {
            throw new ResourceNotFoundException("Licence document", "userId", userId);
        }
        return licenseDocumentStorage.load(user.getLicenseDocumentKey());
    }

    @Transactional
    public AdminPharmacyResponse updatePharmacyStatus(UUID pharmacyId, String status, UUID actorId, String actorEmail, String clientIp) {
        String normalized = status == null ? "" : status.trim().toUpperCase();
        if (!"ACTIVE".equals(normalized) && !"SUSPENDED".equals(normalized)) {
            throw new BusinessRuleViolationException("INVALID_PHARMACY_STATUS", "Status must be ACTIVE or SUSPENDED");
        }
        Pharmacy pharmacy = pharmacyRepository.findById(pharmacyId)
                .orElseThrow(() -> new ResourceNotFoundException("Pharmacy", "id", pharmacyId));
        String oldStatus = pharmacy.getStatus();
        pharmacy.setStatus(normalized);
        pharmacyRepository.save(pharmacy);
        audit(actorId, actorEmail, "PHARMACY_STATUS_CHANGED", "pharmacies", pharmacyId, oldStatus, normalized, clientIp);
        return new AdminPharmacyResponse(pharmacy.getId(), pharmacy.getName(), pharmacy.getCity(), pharmacy.getState(), pharmacy.getStatus());
    }

    @Transactional(readOnly = true)
    public List<ManufacturerApplicationResponse> getManufacturerApplications() {
        return userRepository.findByGlobalRole("ROLE_MANUFACTURER_PENDING").stream()
                .map(this::toManufacturerApplicationResponse)
                .toList();
    }

    @Transactional
    public ManufacturerApplicationResponse reviewManufacturerApplication(
            UUID userId, boolean approved, UUID actorId, String actorEmail, String clientIp) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Manufacturer application", "id", userId));
        if (!"ROLE_MANUFACTURER_PENDING".equals(user.getGlobalRole())
                || user.getManufacturerLicenseNo() == null
                || user.getManufacturerCompanyName() == null) {
            throw new BusinessRuleViolationException("APPLICATION_NOT_PENDING", "This manufacturer application is not pending review");
        }
        String oldRole = user.getGlobalRole();
        if (approved) {
            Manufacturer manufacturer = manufacturerRepository.findByLicenseNoIgnoreCase(user.getManufacturerLicenseNo())
                    .orElseGet(() -> manufacturerRepository.save(new Manufacturer(
                            user.getManufacturerCompanyName(),
                            user.getManufacturerLicenseNo(),
                            user.getManufacturerCountry())));
            if (!manufacturer.getName().equalsIgnoreCase(user.getManufacturerCompanyName())) {
                throw new BusinessRuleViolationException(
                        "MANUFACTURER_LICENSE_CONFLICT",
                        "This licence number is already assigned to a different manufacturer");
            }
            user.setManufacturerId(manufacturer.getId());
            user.setGlobalRole("ROLE_MANUFACTURER");
        } else {
            user.setGlobalRole("ROLE_MANUFACTURER_REJECTED");
        }
        userRepository.save(user);
        audit(actorId, actorEmail,
                approved ? "MANUFACTURER_APPLICATION_APPROVED" : "MANUFACTURER_APPLICATION_REJECTED",
                "users", userId, oldRole, user.getGlobalRole(), clientIp);
        return toManufacturerApplicationResponse(user);
    }

    @Transactional(readOnly = true)
    public List<PharmacistApplicationResponse> getPharmacistApplications() {
        return userRepository.findByGlobalRole("ROLE_PHARMACIST_PENDING").stream()
                .map(user -> {
                    Pharmacy pharmacy = user.getPendingPharmacyId() == null ? null
                            : pharmacyRepository.findById(user.getPendingPharmacyId()).orElse(null);
                    return toPharmacistApplicationResponse(user, pharmacy);
                })
                .toList();
    }

    @Transactional
    public PharmacistApplicationResponse reviewPharmacistApplication(
            UUID userId, boolean approved, UUID actorId, String actorEmail, String clientIp) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Pharmacist application", "id", userId));
        if (!"ROLE_PHARMACIST_PENDING".equals(user.getGlobalRole())) {
            throw new BusinessRuleViolationException("APPLICATION_NOT_PENDING", "This pharmacist application is not pending review");
        }

        Pharmacy pharmacy = null;
        if (approved) {
            pharmacy = user.getPendingPharmacyId() == null
                    ? resolvePharmacyForApproval(user)
                    : pharmacyRepository.findById(user.getPendingPharmacyId())
                            .orElseThrow(() -> new ResourceNotFoundException("Pharmacy", "id", user.getPendingPharmacyId()));
            if (!"ACTIVE".equalsIgnoreCase(pharmacy.getStatus())) {
                throw new BusinessRuleViolationException("PHARMACY_NOT_ACTIVE", "A pharmacist cannot be approved for an inactive pharmacy");
            }
        }

        String oldRole = user.getGlobalRole();
        if (approved) {
            user.setGlobalRole(null);
            user.setPendingPharmacyId(pharmacy.getId());
            pharmacyUserRepository.save(new PharmacyUser(pharmacy.getId(), user, "ROLE_PHARMACIST"));
        } else {
            user.setGlobalRole("ROLE_PHARMACIST_REJECTED");
        }
        userRepository.save(user);
        audit(actorId, actorEmail,
                approved ? "PHARMACIST_APPLICATION_APPROVED" : "PHARMACIST_APPLICATION_REJECTED",
                "users", userId, oldRole, approved ? "ROLE_PHARMACIST" : user.getGlobalRole(), clientIp);
        return toPharmacistApplicationResponse(user, pharmacy);
    }

    private Pharmacy resolvePharmacyForApproval(User user) {
        if (user.getPendingPharmacyLicense() == null) {
            throw new BusinessRuleViolationException("PHARMACY_LICENSE_REQUIRED", "The pharmacy licence details are missing");
        }
        Pharmacy pharmacy = pharmacyRepository.findByLicenseNumber(user.getPendingPharmacyLicense()).orElse(null);
        if (pharmacy != null) {
            if (!pharmacy.getName().equalsIgnoreCase(user.getPendingPharmacyName())) {
                throw new BusinessRuleViolationException(
                        "PHARMACY_LICENSE_CONFLICT",
                        "This pharmacy licence is already assigned to a different pharmacy");
            }
            return pharmacy;
        }
        return pharmacyRepository.save(new Pharmacy(
                user.getPendingPharmacyName(),
                user.getPendingPharmacyLicense(),
                user.getEmail(),
                user.getPhone(),
                user.getPendingPharmacyAddress(),
                user.getPendingPharmacyCity(),
                user.getPendingPharmacyState(),
                user.getPendingPharmacyPostalCode()));
    }

    private PharmacistApplicationResponse toPharmacistApplicationResponse(User user, Pharmacy pharmacy) {
        return new PharmacistApplicationResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getPharmacistLicense(),
                user.getPharmacistCouncil(),
                user.getPharmacistQualification(),
                user.getPharmacistLicenseExpiry(),
                pharmacy == null ? user.getPendingPharmacyName() : pharmacy.getName(),
                pharmacy == null ? user.getPendingPharmacyLicense() : pharmacy.getLicenseNumber(),
                pharmacy == null ? user.getPendingPharmacyAddress() : pharmacy.getAddress(),
                pharmacy == null ? user.getPendingPharmacyCity() : pharmacy.getCity(),
                pharmacy == null ? user.getPendingPharmacyState() : pharmacy.getState(),
                pharmacy == null ? user.getPendingPharmacyPostalCode() : pharmacy.getPostalCode(),
                user.getLicenseDocumentKey() != null);
    }

    private ManufacturerApplicationResponse toManufacturerApplicationResponse(User user) {
        return new ManufacturerApplicationResponse(
                user.getId(),
                user.getManufacturerCompanyName(),
                user.getManufacturerLicenseNo(),
                user.getManufacturerLicenseIssuer(),
                user.getManufacturerLicenseExpiry(),
                user.getManufacturerAddress(),
                user.getManufacturerCity(),
                user.getManufacturerState(),
                user.getManufacturerPostalCode(),
                user.getManufacturerCountry(),
                user.getRepresentativeName(),
                user.getRepresentativeTitle(),
                user.getEmail(),
                user.getPhone(),
                user.getLicenseDocumentKey() != null);
    }

    private AdminUserResponse toAdminUserResponse(User user) {
        List<PharmacyUser> memberships = pharmacyUserRepository.findByUser(user);
        String role = user.getGlobalRole();
        if (role == null) {
            role = memberships.stream()
                    .map(PharmacyUser::getRoleName)
                    .distinct()
                    .map(value -> value.replace("ROLE_", ""))
                    .collect(java.util.stream.Collectors.joining(", "));
        } else {
            role = role.replace("ROLE_", "");
        }
        String status = user.getGlobalRole() != null && user.getGlobalRole().endsWith("_PENDING")
                ? "PENDING REVIEW"
                : user.getGlobalRole() != null && user.getGlobalRole().endsWith("_REJECTED")
                        ? "REJECTED"
                        : user.isActive() ? "ACTIVE" : "INACTIVE";
        Pharmacy pharmacy = user.getPendingPharmacyId() == null
                ? memberships.stream().findFirst()
                        .flatMap(membership -> pharmacyRepository.findById(membership.getPharmacyId())).orElse(null)
                : pharmacyRepository.findById(user.getPendingPharmacyId()).orElse(null);
        boolean pharmacist = role.contains("PHARMACIST");
        return new AdminUserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getPhone(),
                role,
                status,
                pharmacist ? user.getPharmacistLicense() : user.getManufacturerLicenseNo(),
                pharmacist ? user.getPharmacistCouncil() : user.getManufacturerLicenseIssuer(),
                pharmacist ? user.getPharmacistLicenseExpiry() : user.getManufacturerLicenseExpiry(),
                user.getPharmacistCouncil(),
                user.getPharmacistQualification(),
                pharmacy == null ? user.getPendingPharmacyName() : pharmacy.getName(),
                pharmacy == null ? user.getPendingPharmacyLicense() : pharmacy.getLicenseNumber(),
                pharmacy == null ? user.getPendingPharmacyAddress() : pharmacy.getAddress(),
                pharmacy == null ? user.getPendingPharmacyCity() : pharmacy.getCity(),
                pharmacy == null ? user.getPendingPharmacyState() : pharmacy.getState(),
                user.getManufacturerCompanyName(),
                user.getManufacturerAddress(),
                user.getManufacturerCity(),
                user.getManufacturerState(),
                user.getRepresentativeName(),
                user.getRepresentativeTitle(),
                user.getLicenseDocumentKey() != null);
    }

    @Transactional
    public AdminAccountResponse createSystemAdmin(
            AdminAccountRequest request, UUID actorId, String actorEmail, String clientIp) {
        if (userRepository.existsByEmail(request.email())) {
            throw new BusinessRuleViolationException("EMAIL_ALREADY_EXISTS", "A user already exists with this email");
        }
        User user = new User(request.email().trim(), passwordEncoder.encode(request.password()),
                request.fullName().trim(), request.phone());
        user.setGlobalRole("ROLE_SYSTEM_ADMIN");
        user = userRepository.save(user);
        audit(actorId, actorEmail, "SYSTEM_ADMIN_ACCOUNT_CREATED", "users", user.getId(),
                null, "ROLE_SYSTEM_ADMIN", clientIp);
        return new AdminAccountResponse(user.getId(), user.getFullName(), user.getEmail(), user.getGlobalRole());
    }

    private void audit(UUID actorId, String actorEmail, String action, String entityName, UUID entityId,
                       String previousState, String newState, String clientIp) {
        jdbcTemplate.update(
                "INSERT INTO audit_logs (id, user_id, user_email, action, entity_name, entity_id, previous_state, new_state, client_ip, created_at, created_by, version) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, CURRENT_TIMESTAMP, ?, 0)",
                UUID.randomUUID().toString(), actorId.toString(), actorEmail, action, entityName,
                entityId.toString(), previousState, newState, clientIp, actorEmail);
    }
}
