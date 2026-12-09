package com.pharmaguard.admin;

import com.pharmaguard.user.User;
import com.pharmaguard.user.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Component
@Profile("dev")
public class SystemAdminBootstrapRunner implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(SystemAdminBootstrapRunner.class);
    private static final String SYSTEM_ADMIN_ROLE = "ROLE_SYSTEM_ADMIN";
    private static final String CUSTOMER_ROLE = "ROLE_CUSTOMER";

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JdbcTemplate jdbcTemplate;
    private final String bootstrapEmail;
    private final String bootstrapPassword;

    public SystemAdminBootstrapRunner(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JdbcTemplate jdbcTemplate,
            @Value("${pharmaguard.admin.bootstrap-email:}") String bootstrapEmail,
            @Value("${pharmaguard.admin.bootstrap-password:}") String bootstrapPassword) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jdbcTemplate = jdbcTemplate;
        this.bootstrapEmail = bootstrapEmail;
        this.bootstrapPassword = bootstrapPassword;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        boolean hasEmail = bootstrapEmail != null && !bootstrapEmail.isBlank();
        boolean hasPassword = bootstrapPassword != null && !bootstrapPassword.isBlank();
        if (!hasEmail && !hasPassword) {
            return;
        }
        if (!hasEmail || !hasPassword) {
            throw new IllegalStateException("Set both ADMIN_BOOTSTRAP_EMAIL and ADMIN_BOOTSTRAP_PASSWORD to enable admin bootstrap");
        }
        if (userRepository.countByGlobalRole(SYSTEM_ADMIN_ROLE) > 0) {
            log.info("Initial system-admin bootstrap skipped because a system administrator already exists");
            return;
        }

        String email = bootstrapEmail.trim();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalStateException("The configured bootstrap account was not found"));
        if (!CUSTOMER_ROLE.equals(user.getGlobalRole())) {
            throw new IllegalStateException("The configured bootstrap account must have the customer role");
        }
        if (!passwordEncoder.matches(bootstrapPassword, user.getPasswordHash())) {
            throw new IllegalStateException("The configured bootstrap password does not match the customer account");
        }

        user.setGlobalRole(SYSTEM_ADMIN_ROLE);
        userRepository.save(user);
        jdbcTemplate.update(
                "INSERT INTO audit_logs (id, user_id, user_email, action, entity_name, entity_id, previous_state, new_state, client_ip, created_at, created_by, version) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, CURRENT_TIMESTAMP, ?, 0)",
                UUID.randomUUID().toString(), user.getId().toString(), user.getEmail(),
                "SYSTEM_ADMIN_BOOTSTRAPPED", "users", user.getId().toString(),
                CUSTOMER_ROLE, SYSTEM_ADMIN_ROLE, "dev-bootstrap", "dev-bootstrap");
        log.info("Bootstrapped the first system administrator from the configured customer account");
    }
}
