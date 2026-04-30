package com.programa.AutoGuest.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.programa.AutoGuest.dto.request.UserCreateRequest;
import com.programa.AutoGuest.entity.Role;
import com.programa.AutoGuest.entity.User;
import com.programa.AutoGuest.mapper.UserResponseMapper;
import com.programa.AutoGuest.repository.BranchRepository;
import com.programa.AutoGuest.repository.RoleRepository;
import com.programa.AutoGuest.repository.UserRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.mockito.ArgumentCaptor;

class UserServiceTest {

    @Test
    void createNormalizesEmailAndStoresEncodedPassword() {
        UserRepository userRepository = mock(UserRepository.class);
        RoleRepository roleRepository = mock(RoleRepository.class);
        PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
        UserService userService = new UserService(
            userRepository,
            roleRepository,
            mock(BranchRepository.class),
            passwordEncoder,
            new UserResponseMapper()
        );
        Role role = new Role();
        role.setId(1L);
        role.setName("ADMIN");

        when(roleRepository.findById(1L)).thenReturn(Optional.of(role));
        when(userRepository.existsByEmailIgnoreCase("admin@test.com")).thenReturn(false);
        when(passwordEncoder.encode("StrongPass123")).thenReturn("encoded-password");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        userService.create(new UserCreateRequest(
            1L,
            null,
            " Ana ",
            " Perez ",
            null,
            null,
            " Admin@Test.COM ",
            "StrongPass123",
            null,
            null
        ));

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        User created = userCaptor.getValue();

        assertThat(created.getEmail()).isEqualTo("admin@test.com");
        assertThat(created.getPassword()).isEqualTo("encoded-password");
        assertThat(created.getRole()).isSameAs(role);
        assertThat(created.getFirstName()).isEqualTo("Ana");
        assertThat(created.getLastName()).isEqualTo("Perez");
    }
}
