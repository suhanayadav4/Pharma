package com.pharmaguard.auth;

import com.pharmaguard.auth.dto.AuthResponse;
import com.pharmaguard.auth.dto.LoginRequest;
import com.pharmaguard.auth.dto.PharmacySignupOption;
import com.pharmaguard.auth.dto.RegisterRequest;
import com.pharmaguard.auth.dto.UserProfileResponse;
import com.pharmaguard.auth.jwt.JwtTokenProvider;
import com.pharmaguard.common.exception.BusinessRuleViolationException;
import com.pharmaguard.common.exception.ResourceNotFoundException;
import com.pharmaguard.pharmacy.Pharmacy;
import com.pharmaguard.pharmacy.PharmacyRepository;
import com.pharmaguard.pharmacy.PharmacyUser;
import com.pharmaguard.pharmacy.PharmacyUserRepository;
import com.pharmaguard.user.User;
import com.pharmaguard.user.UserRepository;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.time.LocalDate;
import java.util.stream.Collectors;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PharmacyRepository pharmacyRepository;
    private final PharmacyUserRepository pharmacyUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider tokenProvider;
    private final LicenseDocumentStorageService licenseDocumentStorage;

    public AuthService(UserRepository userRepository,
                       PharmacyRepository pharmacyRepository,
                       PharmacyUserRepository pharmacyUserRepository,
                       PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager,
                       JwtTokenProvider tokenProvider,
                       LicenseDocumentStorageService licenseDocumentStorage) {
        this.userRepository = userRepository;
        this.pharmacyRepository = pharmacyRepository;
        this.pharmacyUserRepository = pharmacyUserRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.tokenProvider = tokenProvider;
        this.licenseDocumentStorage = licenseDocumentStorage;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request, MultipartFile licenseDocument) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BusinessRuleViolationException("EMAIL_ALREADY_EXISTS", "A user already exists with email: " + request.getEmail());
        }

        String requestedRole = request.getRoleName() != null ? request.getRoleName().trim().toUpperCase() : "ROLE_STAFF";
        String assignedRole;
        UUID manufacturerId = null;
        boolean regulatedApplication = false;
        if ("ROLE_CUSTOMER".equals(requestedRole)) {
            if (request.getPharmacyId() != null) {
                throw new BusinessRuleViolationException("INVALID_CUSTOMER_TENANT", "Customer accounts cannot be assigned to a pharmacy tenant");
            }
            assignedRole = "ROLE_CUSTOMER";
        } else if ("ROLE_MANUFACTURER".equals(requestedRole)) {
            if (request.getPharmacyId() != null) {
                throw new BusinessRuleViolationException("INVALID_MANUFACTURER_TENANT", "Manufacturer accounts cannot be assigned to a pharmacy tenant");
            }
            validateManufacturerApplication(request, licenseDocument);
            assignedRole = "ROLE_MANUFACTURER_PENDING";
            regulatedApplication = true;
        } else if ("ROLE_PHARMACIST".equals(requestedRole)) {
            if (request.getPharmacyId() != null) {
                throw new BusinessRuleViolationException("INVALID_PHARMACIST_TENANT", "Enter pharmacy details instead of selecting an existing pharmacy");
            }
            validatePharmacistApplication(request, licenseDocument);
            assignedRole = "ROLE_PHARMACIST_PENDING";
            regulatedApplication = true;
        } else {
            throw new BusinessRuleViolationException(
                    "ROLE_PROVISIONED_BY_ADMIN", "Pharmacy staff and administrator accounts must be provisioned by an authorized administrator");
        }

        String documentKey = regulatedApplication ? licenseDocumentStorage.store(licenseDocument) : null;
        User user = new User(
                request.getEmail(),
                passwordEncoder.encode(request.getPassword()),
                request.getFullName(),
                request.getPhone()
        );
        user.setGlobalRole(assignedRole);
        user.setManufacturerId(manufacturerId);
        user.setLicenseDocumentKey(documentKey);
        if ("ROLE_PHARMACIST".equals(requestedRole)) {
            user.setPharmacistLicense(trim(request.getPharmacistLicense()));
            user.setPendingPharmacyName(trim(request.getPharmacyName()));
            user.setPendingPharmacyLicense(trim(request.getPharmacyLicenseNumber()));
            user.setPendingPharmacyAddress(trim(request.getPharmacyAddress()));
            user.setPendingPharmacyCity(trim(request.getPharmacyCity()));
            user.setPendingPharmacyState(trim(request.getPharmacyState()));
            user.setPendingPharmacyPostalCode(trim(request.getPharmacyPostalCode()));
            user.setPharmacistCouncil(trim(request.getPharmacistCouncil()));
            user.setPharmacistQualification(trim(request.getPharmacistQualification()));
            user.setPharmacistLicenseExpiry(request.getPharmacistLicenseExpiry());
        } else if ("ROLE_MANUFACTURER".equals(requestedRole)) {
            user.setManufacturerCompanyName(trim(request.getCompanyName()));
            user.setManufacturerLicenseNo(trim(request.getManufacturerLicense()));
            user.setManufacturerLicenseIssuer(trim(request.getManufacturerLicenseIssuer()));
            user.setManufacturerLicenseExpiry(request.getManufacturerLicenseExpiry());
            user.setManufacturerAddress(trim(request.getManufacturerAddress()));
            user.setManufacturerCity(trim(request.getManufacturerCity()));
            user.setManufacturerState(trim(request.getManufacturerState()));
            user.setManufacturerPostalCode(trim(request.getManufacturerPostalCode()));
            user.setManufacturerCountry(trim(request.getManufacturerCountry()));
            user.setRepresentativeName(trim(request.getRepresentativeName()));
            user.setRepresentativeTitle(trim(request.getRepresentativeTitle()));
        }
        try {
            user = userRepository.save(user);
        } catch (RuntimeException ex) {
            if (documentKey != null) {
                try {
                    licenseDocumentStorage.delete(documentKey);
                } catch (RuntimeException cleanupFailure) {
                    ex.addSuppressed(cleanupFailure);
                }
            }
            throw ex;
        }

        UserPrincipal principal = new UserPrincipal(
                user.getId(),
                user.getEmail(),
                user.getPasswordHash(),
                user.getFullName(),
                null,
                manufacturerId,
                Collections.singletonList(() -> assignedRole),
                user.isActive()
        );

        String token = tokenProvider.generateToken(principal);

        return new AuthResponse(
                token,
                user.getId(),
                user.getEmail(),
                user.getFullName(),
                null,
                null,
                Collections.singletonList(assignedRole)
        );
    }

    private void validatePharmacistApplication(RegisterRequest request, MultipartFile document) {
        require(request.getPhone(), "A mobile number is required");
        require(request.getPharmacyName(), "Pharmacy name is required");
        require(request.getPharmacyLicenseNumber(), "Pharmacy drug licence number is required");
        require(request.getPharmacyAddress(), "Pharmacy address is required");
        require(request.getPharmacyCity(), "Pharmacy city is required");
        require(request.getPharmacyState(), "Pharmacy state is required");
        require(request.getPharmacyPostalCode(), "Pharmacy postal code is required");
        require(request.getPharmacistLicense(), "Pharmacist registration number is required");
        require(request.getPharmacistCouncil(), "Pharmacy council is required");
        require(request.getPharmacistQualification(), "Pharmacist qualification is required");
        requireCurrentExpiry(request.getPharmacistLicenseExpiry(), "Pharmacist licence expiry date is required");
        requireDocument(document);
    }

    private void validateManufacturerApplication(RegisterRequest request, MultipartFile document) {
        require(request.getPhone(), "A mobile number is required");
        require(request.getCompanyName(), "Registered manufacturer name is required");
        require(request.getManufacturerLicense(), "Manufacturing drug licence number is required");
        require(request.getManufacturerLicenseIssuer(), "Licence issuing authority is required");
        requireCurrentExpiry(request.getManufacturerLicenseExpiry(), "Manufacturing licence expiry date is required");
        require(request.getManufacturerAddress(), "Registered address is required");
        require(request.getManufacturerCity(), "City is required");
        require(request.getManufacturerState(), "State is required");
        require(request.getManufacturerPostalCode(), "Postal code is required");
        require(request.getManufacturerCountry(), "Country is required");
        require(request.getRepresentativeName(), "Authorized representative name is required");
        require(request.getRepresentativeTitle(), "Authorized representative title is required");
        requireDocument(document);
    }

    private void requireDocument(MultipartFile document) {
        if (document == null || document.isEmpty()) {
            throw new BusinessRuleViolationException("LICENSE_DOCUMENT_REQUIRED", "Upload a licence document");
        }
    }

    private void require(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new BusinessRuleViolationException("APPLICATION_FIELD_REQUIRED", message);
        }
    }

    private void requireCurrentExpiry(LocalDate expiry, String missingMessage) {
        if (expiry == null) {
            throw new BusinessRuleViolationException("LICENSE_EXPIRY_REQUIRED", missingMessage);
        }
        if (!expiry.isAfter(LocalDate.now())) {
            throw new BusinessRuleViolationException("LICENSE_EXPIRED", "The licence must have a future expiry date");
        }
    }

    private String trim(String value) {
        return value == null ? null : value.trim();
    }

    @Transactional(readOnly = true)
    public List<PharmacySignupOption> getPharmacySignupOptions() {
        return pharmacyRepository.findByDirectoryListedTrueAndStatusIgnoreCase("ACTIVE").stream()
                .sorted(java.util.Comparator.comparing(Pharmacy::getName, String.CASE_INSENSITIVE_ORDER))
                .map(pharmacy -> new PharmacySignupOption(
                        pharmacy.getId(), pharmacy.getName(), pharmacy.getCity(), pharmacy.getState()))
                .toList();
    }

    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();
        String token = tokenProvider.generateToken(principal);

        String pharmacyName = null;
        if (principal.getPharmacyId() != null) {
            pharmacyName = pharmacyRepository.findById(principal.getPharmacyId())
                    .map(Pharmacy::getName)
                    .orElse(null);
        }

        List<String> roles = principal.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList());

        return new AuthResponse(
                token,
                principal.getId(),
                principal.getUsername(),
                principal.getFullName(),
                principal.getPharmacyId(),
                pharmacyName,
                roles
        );
    }

    @Transactional(readOnly = true)
    public UserProfileResponse getCurrentUserProfile(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", email));

        List<PharmacyUser> memberships = pharmacyUserRepository.findByUser(user);
        UUID pharmacyId = null;
        String pharmacyName = null;
        List<String> roles = user.getGlobalRole() == null
                ? Collections.singletonList("ROLE_STAFF")
                : Collections.singletonList(user.getGlobalRole());

        if (user.getGlobalRole() != null) {
            return new UserProfileResponse(
                    user.getId(),
                    user.getEmail(),
                    user.getFullName(),
                    user.getPhone(),
                    null,
                    null,
                    roles
            );
        }

        if (!memberships.isEmpty()) {
            PharmacyUser primary = memberships.stream()
                    .filter(PharmacyUser::isPrimaryBranch)
                    .findFirst()
                    .orElse(memberships.get(0));

            pharmacyId = primary.getPharmacyId();
            pharmacyName = pharmacyRepository.findById(pharmacyId)
                    .map(Pharmacy::getName)
                    .orElse(null);

            roles = memberships.stream()
                    .map(PharmacyUser::getRoleName)
                    .distinct()
                    .collect(Collectors.toList());
        }

        return new UserProfileResponse(
                user.getId(),
                user.getEmail(),
                user.getFullName(),
                user.getPhone(),
                pharmacyId,
                pharmacyName,
                roles
        );
    }
}
