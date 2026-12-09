package com.pharmaguard;

import com.pharmaguard.auth.AuthService;
import com.pharmaguard.auth.LicenseDocumentStorageService;
import com.pharmaguard.auth.UserPrincipal;
import com.pharmaguard.auth.dto.AuthResponse;
import com.pharmaguard.auth.dto.RegisterRequest;
import com.pharmaguard.auth.jwt.JwtTokenProvider;
import com.pharmaguard.common.exception.BusinessRuleViolationException;
import com.pharmaguard.pharmacy.PharmacyRepository;
import com.pharmaguard.pharmacy.PharmacyUserRepository;
import com.pharmaguard.user.User;
import com.pharmaguard.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class AuthServiceRegistrationTest {

    @Mock private UserRepository userRepository;
    @Mock private PharmacyRepository pharmacyRepository;
    @Mock private PharmacyUserRepository pharmacyUserRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private AuthenticationManager authenticationManager;
    @Mock private JwtTokenProvider tokenProvider;
    @Mock private LicenseDocumentStorageService licenseDocumentStorage;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        authService = new AuthService(userRepository, pharmacyRepository, pharmacyUserRepository,
                passwordEncoder, authenticationManager, tokenProvider, licenseDocumentStorage);
    }

    @Test
    void pharmacistRegistrationStoresTypedPharmacyAndProfessionalDetailsPendingReview() {
        RegisterRequest request = pharmacistRequest();
        MultipartFile document = validDocument();
        given(userRepository.existsByEmail(request.getEmail())).willReturn(false);
        given(licenseDocumentStorage.store(document)).willReturn("123e4567-e89b-12d3-a456-426614174000.pdf");
        given(passwordEncoder.encode(request.getPassword())).willReturn("encoded-password");
        given(userRepository.save(any(User.class))).willAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(UUID.randomUUID());
            return user;
        });
        given(tokenProvider.generateToken(any(UserPrincipal.class))).willReturn("signed-token");

        AuthResponse response = authService.register(request, document);

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        User createdUser = userCaptor.getValue();
        assertEquals("ROLE_PHARMACIST_PENDING", createdUser.getGlobalRole());
        assertNull(createdUser.getPendingPharmacyId());
        assertEquals("PH-12345", createdUser.getPharmacistLicense());
        assertEquals("Community Pharmacy", createdUser.getPendingPharmacyName());
        assertEquals("PHARMACY-987", createdUser.getPendingPharmacyLicense());
        assertEquals("GPharm", createdUser.getPharmacistQualification());
        assertEquals("123e4567-e89b-12d3-a456-426614174000.pdf", createdUser.getLicenseDocumentKey());
        assertEquals("ROLE_PHARMACIST_PENDING", response.getRoles().get(0));
    }

    @Test
    void customerRegistrationDoesNotRequireOrStoreProfessionalDocument() {
        RegisterRequest request = new RegisterRequest();
        request.setEmail("customer@example.com");
        request.setPassword("password123");
        request.setFullName("Test Customer");
        request.setRoleName("ROLE_CUSTOMER");
        given(userRepository.existsByEmail(request.getEmail())).willReturn(false);
        given(passwordEncoder.encode(request.getPassword())).willReturn("encoded-password");
        given(userRepository.save(any(User.class))).willAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(UUID.randomUUID());
            return user;
        });
        given(tokenProvider.generateToken(any(UserPrincipal.class))).willReturn("signed-token");

        AuthResponse response = authService.register(request, null);

        assertEquals("ROLE_CUSTOMER", response.getRoles().get(0));
        verify(licenseDocumentStorage, never()).store(any());
    }

    @Test
    void pharmacistRegistrationRejectsSelectedPharmacy() {
        RegisterRequest request = pharmacistRequest();
        request.setPharmacyId(UUID.randomUUID());
        given(userRepository.existsByEmail(request.getEmail())).willReturn(false);

        assertThrows(BusinessRuleViolationException.class, () -> authService.register(request, validDocument()));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void pharmacistRegistrationRequiresUploadedLicenceDocument() {
        RegisterRequest request = pharmacistRequest();
        given(userRepository.existsByEmail(request.getEmail())).willReturn(false);

        assertThrows(BusinessRuleViolationException.class, () -> authService.register(request, null));
        verify(userRepository, never()).save(any(User.class));
    }

    private RegisterRequest pharmacistRequest() {
        RegisterRequest request = new RegisterRequest();
        request.setEmail("pharmacist@example.com");
        request.setPassword("password123");
        request.setFullName("Test Pharmacist");
        request.setPhone("+1 555 0100");
        request.setRoleName("ROLE_PHARMACIST");
        request.setPharmacyName("Community Pharmacy");
        request.setPharmacyLicenseNumber("PHARMACY-987");
        request.setPharmacyAddress("12 Main Street");
        request.setPharmacyCity("Springfield");
        request.setPharmacyState("CA");
        request.setPharmacyPostalCode("90210");
        request.setPharmacistLicense("PH-12345");
        request.setPharmacistCouncil("State Pharmacy Council");
        request.setPharmacistQualification("GPharm");
        request.setPharmacistLicenseExpiry(LocalDate.now().plusYears(2));
        return request;
    }

    private MultipartFile validDocument() {
        return new MockMultipartFile(
                "licenseDocument",
                "licence.pdf",
                "application/pdf",
                "%PDF-1.7".getBytes(StandardCharsets.UTF_8));
    }
}
