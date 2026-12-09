package com.pharmaguard.auth;

import com.pharmaguard.pharmacy.PharmacyUser;
import com.pharmaguard.pharmacy.PharmacyUserRepository;
import com.pharmaguard.user.User;
import com.pharmaguard.user.UserRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Loads user details and assigned tenant roles for Spring Security authentication.
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;
    private final PharmacyUserRepository pharmacyUserRepository;

    public CustomUserDetailsService(UserRepository userRepository, PharmacyUserRepository pharmacyUserRepository) {
        this.userRepository = userRepository;
        this.pharmacyUserRepository = pharmacyUserRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + email));

        if (user.getGlobalRole() != null && !user.getGlobalRole().isBlank()) {
            return new UserPrincipal(
                    user.getId(),
                    user.getEmail(),
                    user.getPasswordHash(),
                    user.getFullName(),
                    null,
                    user.getManufacturerId(),
                    Collections.singletonList(new SimpleGrantedAuthority(user.getGlobalRole())),
                    user.isActive()
            );
        }

        List<PharmacyUser> memberships = pharmacyUserRepository.findByUser(user);

        UUID primaryPharmacyId = null;
        List<SimpleGrantedAuthority> authorities;

        if (!memberships.isEmpty()) {
            Optional<PharmacyUser> primary = memberships.stream()
                    .filter(PharmacyUser::isPrimaryBranch)
                    .findFirst();
            PharmacyUser selected = primary.orElse(memberships.get(0));
            primaryPharmacyId = selected.getPharmacyId();

            authorities = memberships.stream()
                    .map(m -> new SimpleGrantedAuthority(m.getRoleName()))
                    .collect(Collectors.toList());
        } else {
            authorities = Collections.singletonList(new SimpleGrantedAuthority("ROLE_STAFF"));
        }

        return new UserPrincipal(
                user.getId(),
                user.getEmail(),
                user.getPasswordHash(),
                user.getFullName(),
                primaryPharmacyId,
                authorities,
                user.isActive()
        );
    }
}
