package com.programa.AutoGuest.config;

import com.programa.AutoGuest.entity.Role;
import com.programa.AutoGuest.entity.User;
import com.programa.AutoGuest.entity.enums.UserStatus;
import com.programa.AutoGuest.repository.RoleRepository;
import com.programa.AutoGuest.repository.UserRepository;
import java.time.LocalDate;
import org.springframework.boot.CommandLineRunner;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class SecurityDataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final boolean bootstrapEnabled;
    private final String adminEmail;
    private final String adminPassword;
    private final String managerEmail;
    private final String managerPassword;
    private final String receptionistEmail;
    private final String receptionistPassword;
    private final String mechanicEmail;
    private final String mechanicPassword;

    public SecurityDataInitializer(
        RoleRepository roleRepository,
        UserRepository userRepository,
        PasswordEncoder passwordEncoder,
        @Value("${autogest.bootstrap.enabled:true}") boolean bootstrapEnabled,
        @Value("${autogest.bootstrap.admin.email}") String adminEmail,
        @Value("${autogest.bootstrap.admin.password:}") String adminPassword,
        @Value("${autogest.bootstrap.manager.email}") String managerEmail,
        @Value("${autogest.bootstrap.manager.password:}") String managerPassword,
        @Value("${autogest.bootstrap.receptionist.email}") String receptionistEmail,
        @Value("${autogest.bootstrap.receptionist.password:}") String receptionistPassword,
        @Value("${autogest.bootstrap.mechanic.email}") String mechanicEmail,
        @Value("${autogest.bootstrap.mechanic.password:}") String mechanicPassword
    ) {
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.bootstrapEnabled = bootstrapEnabled;
        this.adminEmail = adminEmail;
        this.adminPassword = adminPassword;
        this.managerEmail = managerEmail;
        this.managerPassword = managerPassword;
        this.receptionistEmail = receptionistEmail;
        this.receptionistPassword = receptionistPassword;
        this.mechanicEmail = mechanicEmail;
        this.mechanicPassword = mechanicPassword;
    }

    @Override
    @Transactional
    public void run(String... args) {
        Role adminRole = findOrCreateRole("ADMIN", "Acceso completo al sistema");
        Role managerRole = findOrCreateRole("MANAGER", "Gestion operativa y administrativa");
        Role receptionistRole = findOrCreateRole("RECEPTIONIST", "Gestion de clientes, citas y recepcion");
        Role mechanicRole = findOrCreateRole("MECHANIC", "Gestion de servicios y ordenes de trabajo");

        if (!bootstrapEnabled) {
            return;
        }

        createDefaultUserIfConfigured(adminRole, adminEmail, adminPassword, "Administrador", "AutoGest");
        createDefaultUserIfConfigured(managerRole, managerEmail, managerPassword, "Manager", "AutoGest");
        createDefaultUserIfConfigured(receptionistRole, receptionistEmail, receptionistPassword, "Recepcion", "AutoGest");
        createDefaultUserIfConfigured(mechanicRole, mechanicEmail, mechanicPassword, "Mecanico", "AutoGest");
    }

    private Role findOrCreateRole(String name, String description) {
        return roleRepository.findByName(name)
            .orElseGet(() -> {
                Role role = new Role();
                role.setName(name);
                role.setDescription(description);
                return roleRepository.save(role);
            });
    }

    private void createDefaultUserIfConfigured(
        Role role,
        String email,
        String password,
        String firstName,
        String lastName
    ) {
        if (isBlank(email) || isBlank(password)) {
            return;
        }

        String normalizedEmail = email.trim().toLowerCase();
        userRepository.findByEmailIgnoreCase(normalizedEmail).ifPresentOrElse(existingUser -> {
            existingUser.setRole(role);
            existingUser.setPassword(passwordEncoder.encode(password));
            existingUser.setStatus(UserStatus.ACTIVE);
            userRepository.save(existingUser);
        }, () -> createUser(role, normalizedEmail, password, firstName, lastName));
    }

    private void createUser(
        Role role,
        String email,
        String password,
        String firstName,
        String lastName
    ) {
        User user = new User();
        user.setRole(role);
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setStatus(UserStatus.ACTIVE);
        user.setHireDate(LocalDate.now());

        userRepository.save(user);
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
