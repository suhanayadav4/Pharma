package com.pharmaguard;

import com.pharmaguard.admin.SystemAdminBootstrapRunner;
import com.pharmaguard.user.User;
import com.pharmaguard.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class SystemAdminBootstrapRunnerTest {

    @Mock private UserRepository userRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private JdbcTemplate jdbcTemplate;

    private User customer;

    @BeforeEach
    void setUp() {
        customer = new User("owner@example.com", "hashed-password", "Prototype Owner", null);
        customer.setId(UUID.randomUUID());
        customer.setGlobalRole("ROLE_CUSTOMER");
    }

    @Test
    void promotesMatchingCustomerOnlyWhenNoSystemAdminExists() throws Exception {
        given(userRepository.countByGlobalRole("ROLE_SYSTEM_ADMIN")).willReturn(0L);
        given(userRepository.findByEmail("owner@example.com")).willReturn(Optional.of(customer));
        given(passwordEncoder.matches("configured-password", "hashed-password")).willReturn(true);

        runner("owner@example.com", "configured-password").run(null);

        assertEquals("ROLE_SYSTEM_ADMIN", customer.getGlobalRole());
        verify(userRepository).save(customer);
    }

    @Test
    void leavesAccountsUnchangedWhenSystemAdminAlreadyExists() throws Exception {
        given(userRepository.countByGlobalRole("ROLE_SYSTEM_ADMIN")).willReturn(1L);

        runner("owner@example.com", "configured-password").run(null);

        assertEquals("ROLE_CUSTOMER", customer.getGlobalRole());
        verify(userRepository, never()).findByEmail(any());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void rejectsBootstrapWhenConfiguredPasswordDoesNotMatch() {
        given(userRepository.countByGlobalRole("ROLE_SYSTEM_ADMIN")).willReturn(0L);
        given(userRepository.findByEmail("owner@example.com")).willReturn(Optional.of(customer));
        given(passwordEncoder.matches("wrong-password", "hashed-password")).willReturn(false);

        assertThrows(IllegalStateException.class,
                () -> runner("owner@example.com", "wrong-password").run(null));

        assertEquals("ROLE_CUSTOMER", customer.getGlobalRole());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void rejectsIncompleteBootstrapConfiguration() {
        assertThrows(IllegalStateException.class,
                () -> runner("owner@example.com", "").run(null));
    }

    private SystemAdminBootstrapRunner runner(String email, String password) {
        return new SystemAdminBootstrapRunner(userRepository, passwordEncoder, jdbcTemplate, email, password);
    }
}
