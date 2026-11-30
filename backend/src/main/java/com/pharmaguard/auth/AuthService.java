package com.pharmaguard.auth;

import com.pharmaguard.auth.dto.AuthResponse;
import com.pharmaguard.auth.dto.LoginRequest;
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
import java.util.stream.Collectors;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PharmacyRepository pharmacyRepository;
    private final PharmacyUserRepository pharmacyUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider tokenProvider;

    public AuthService(UserRepository userRepository,
                       PharmacyRepository pharmacyRepository,
                       PharmacyUserRepository pharmacyUserRepository,
                       PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager,
                       JwtTokenProvider tokenProvider) {
        this.userRepository = userRepository;
        this.pharmacyRepository = pharmacyRepository;
        this.pharmacyUserRepository = pharmacyUserRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.tokenProvider = tokenProvider;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BusinessRuleViolationException("EMAIL_ALREADY_EXISTS", "A user already exists with email: " + request.getEmail());
        }

        User user = new User(
                request.getEmail(),
                passwordEncoder.encode(request.getPassword()),
                request.getFullName(),
                request.getPhone()
        );
        user = userRepository.save(user);

        UUID pharmacyId = request.getPharmacyId();
        String pharmacyName = null;
        String roleName = request.getRoleName() != null ? request.getRoleName() : "ROLE_STAFF";

        if (pharmacyId != null) {
            Pharmacy pharmacy = pharmacyRepository.findById(pharmacyId)
                    .orElseThrow(() -> new ResourceNotFoundException("Pharmacy", "id", pharmacyId));
            pharmacyName = pharmacy.getName();

            PharmacyUser pharmacyUser = new PharmacyUser(pharmacy.getId(), user, roleName);
            pharmacyUserRepository.save(pharmacyUser);
        }

        UserPrincipal principal = new UserPrincipal(
                user.getId(),
                user.getEmail(),
                user.getPasswordHash(),
                user.getFullName(),
                pharmacyId,
                Collections.singletonList(() -> roleName),
                user.isActive()
        );

        String token = tokenProvider.generateToken(principal);

        return new AuthResponse(
                token,
                user.getId(),
                user.getEmail(),
                user.getFullName(),
                pharmacyId,
                pharmacyName,
                Collections.singletonList(roleName)
        );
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
        List<String> roles = Collections.singletonList("ROLE_STAFF");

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
