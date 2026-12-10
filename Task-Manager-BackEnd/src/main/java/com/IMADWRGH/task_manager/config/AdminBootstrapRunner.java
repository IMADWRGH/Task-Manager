package com.IMADWRGH.task_manager.config;

import com.IMADWRGH.task_manager.entities.Role;
import com.IMADWRGH.task_manager.entities.User;
import com.IMADWRGH.task_manager.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Seeds the first global ADMIN from configuration so an operator is not locked
 * out of {@code /api/admin/**}. Controlled by:
 * <ul>
 *     <li>{@code app.bootstrap.admin-email} (REQUIRED to enable)</li>
 *     <li>{@code app.bootstrap.admin-password} (only used to create a new user)</li>
 * </ul>
 * If the user exists it is promoted to ADMIN; otherwise a new admin is created
 * when a password is supplied.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AdminBootstrapRunner implements CommandLineRunner {

    private final UserRepository userRepo;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.bootstrap.admin-email:}")
    private String adminEmail;

    @Value("${app.bootstrap.admin-password:}")
    private String adminPassword;

    @Override
    public void run(String... args) {
        if (adminEmail == null || adminEmail.isBlank()) {
            return;
        }

        String email = adminEmail.trim();
        Optional<User> existing = userRepo.findByEmail(email);

        if (existing.isPresent()) {
            User user = existing.get();
            if (user.getRole() != Role.ADMIN) {
                user.setRole(Role.ADMIN);
                userRepo.save(user);
                log.info("Admin bootstrap: promoted existing user '{}' to ADMIN", email);
            }
            return;
        }

        if (adminPassword == null || adminPassword.isBlank()) {
            log.warn("Admin bootstrap: user '{}' not found and no admin password configured; skipping", email);
            return;
        }

        User admin = new User();
        admin.setFirstName("Admin");
        admin.setLastName("Admin");
        admin.setEmail(email);
        admin.setPassword(passwordEncoder.encode(adminPassword));
        admin.setEmailVerified(true);
        admin.setRole(Role.ADMIN);
        userRepo.save(admin);
        log.info("Admin bootstrap: created admin user '{}'", email);
    }
}
