package com.programa.AutoGuest.config;

import com.programa.AutoGuest.entity.Role;
import com.programa.AutoGuest.entity.User;
import com.programa.AutoGuest.entity.enums.UserStatus;
import com.programa.AutoGuest.repository.UserRepository;
import java.util.Locale;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }

    @Bean
    public UserDetailsService userDetailsService(UserRepository userRepository) {
        return email -> {
            User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado."));

            if (user.getStatus() != UserStatus.ACTIVE) {
                throw new DisabledException("Usuario inactivo.");
            }

            return org.springframework.security.core.userdetails.User
                .withUsername(user.getEmail())
                .password(user.getPassword())
                .authorities(toAuthority(user.getRole()))
                .build();
        };
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/users/**", "/api/roles/**", "/api/company-configs/**", "/api/branches/**")
                    .hasRole("ADMIN")
                .requestMatchers("/api/reports/**")
                    .hasAnyRole("ADMIN", "MANAGER")
                .requestMatchers(HttpMethod.GET, "/api/dashboard/**")
                    .hasAnyRole("ADMIN", "MANAGER", "RECEPTIONIST")
                .requestMatchers("/api/customers/**", "/api/vehicles/**", "/api/appointments/**")
                    .hasAnyRole("ADMIN", "MANAGER", "RECEPTIONIST")
                .requestMatchers("/api/work-orders/**", "/api/work-order-service-items/**", "/api/work-order-products/**", "/api/history/**")
                    .hasAnyRole("ADMIN", "MANAGER", "RECEPTIONIST", "MECHANIC")
                .requestMatchers("/api/products/**", "/api/product-categories/**", "/api/inventory-items/**", "/api/warehouses/**", "/api/suppliers/**")
                    .hasAnyRole("ADMIN", "MANAGER")
                .requestMatchers("/api/services/**", "/api/service-categories/**")
                    .hasAnyRole("ADMIN", "MANAGER", "MECHANIC")
                .requestMatchers("/api/invoices/**", "/api/invoice-items/**", "/api/payments/**")
                    .hasAnyRole("ADMIN", "MANAGER")
                .anyRequest().authenticated()
            )
            .httpBasic(Customizer.withDefaults());

        return http.build();
    }

    private String toAuthority(Role role) {
        String roleName = role != null && role.getName() != null ? role.getName() : "USER";
        return "ROLE_" + roleName.trim().toUpperCase(Locale.ROOT);
    }
}
