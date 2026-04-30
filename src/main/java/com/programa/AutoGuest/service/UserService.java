package com.programa.AutoGuest.service;

import com.programa.AutoGuest.dto.UserResponse;
import com.programa.AutoGuest.dto.request.UserCreateRequest;
import com.programa.AutoGuest.dto.request.UserUpdateRequest;
import com.programa.AutoGuest.entity.Branch;
import com.programa.AutoGuest.entity.Role;
import com.programa.AutoGuest.entity.User;
import com.programa.AutoGuest.entity.enums.UserStatus;
import com.programa.AutoGuest.mapper.UserResponseMapper;
import com.programa.AutoGuest.repository.BranchRepository;
import com.programa.AutoGuest.repository.RoleRepository;
import com.programa.AutoGuest.repository.UserRepository;
import java.time.LocalDate;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService extends AbstractCrudService<User, Long> {

    private final UserRepository repository;
    private final RoleRepository roleRepository;
    private final BranchRepository branchRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserResponseMapper mapper;

    public UserService(
        UserRepository repository,
        RoleRepository roleRepository,
        BranchRepository branchRepository,
        PasswordEncoder passwordEncoder,
        UserResponseMapper mapper
    ) {
        super(repository);
        this.repository = repository;
        this.roleRepository = roleRepository;
        this.branchRepository = branchRepository;
        this.passwordEncoder = passwordEncoder;
        this.mapper = mapper;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<User> findAll(Pageable pageable) {
        return repository.findAllByOrderByLastNameAscFirstNameAsc(pageable);
    }

    @Transactional(readOnly = true)
    public Page<UserResponse> findAllResponses(Pageable pageable) {
        return repository.findAllByOrderByLastNameAscFirstNameAsc(pageable)
            .map(mapper::toUserResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> findById(Long id) {
        return repository.findDetailedById(id);
    }

    @Transactional(readOnly = true)
    public Optional<UserResponse> findResponseById(Long id) {
        return repository.findDetailedById(id).map(mapper::toUserResponse);
    }

    @Transactional
    public UserResponse create(UserCreateRequest request) {
        String email = normalizeEmail(request.email());
        if (repository.existsByEmailIgnoreCase(email)) {
            throw new IllegalArgumentException("Ya existe un usuario registrado con el email: " + email);
        }

        User user = new User();
        applyUserData(user, request.roleId(), request.branchId(), request.firstName(), request.lastName(),
            request.documentNumber(), request.phone(), email, request.status(), request.hireDate());
        user.setPassword(passwordEncoder.encode(request.password()));
        return mapper.toUserResponse(repository.save(user));
    }

    @Transactional
    public UserResponse update(Long id, UserUpdateRequest request) {
        User user = getById(id);
        String email = normalizeEmail(request.email());
        if (repository.existsByEmailIgnoreCaseAndIdNot(email, id)) {
            throw new IllegalArgumentException("Ya existe otro usuario registrado con el email: " + email);
        }

        applyUserData(user, request.roleId(), request.branchId(), request.firstName(), request.lastName(),
            request.documentNumber(), request.phone(), email, request.status(), request.hireDate());
        if (request.password() != null && !request.password().isBlank()) {
            user.setPassword(passwordEncoder.encode(request.password()));
        }

        return mapper.toUserResponse(repository.save(user));
    }

    private void applyUserData(
        User user,
        Long roleId,
        Long branchId,
        String firstName,
        String lastName,
        String documentNumber,
        String phone,
        String email,
        UserStatus status,
        LocalDate hireDate
    ) {
        user.setRole(resolveRole(roleId));
        user.setBranch(resolveBranch(branchId));
        user.setFirstName(trim(firstName));
        user.setLastName(trim(lastName));
        user.setDocumentNumber(trimToNull(documentNumber));
        user.setPhone(trimToNull(phone));
        user.setEmail(email);
        user.setStatus(status != null ? status : UserStatus.ACTIVE);
        user.setHireDate(hireDate);
    }

    private Role resolveRole(Long roleId) {
        if (roleId == null) {
            throw new IllegalArgumentException("El rol del usuario es obligatorio.");
        }

        return roleRepository.findById(roleId)
            .orElseThrow(() -> new IllegalArgumentException("Rol no encontrado para el usuario."));
    }

    private Branch resolveBranch(Long branchId) {
        if (branchId == null) {
            return null;
        }

        return branchRepository.findById(branchId)
            .orElseThrow(() -> new IllegalArgumentException("Sucursal no encontrada para el usuario."));
    }

    private String normalizeEmail(String value) {
        String email = trim(value);
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("El email del usuario es obligatorio.");
        }
        return email.toLowerCase();
    }

    private String trim(String value) {
        return value != null ? value.trim() : null;
    }

    private String trimToNull(String value) {
        String trimmed = trim(value);
        return trimmed == null || trimmed.isBlank() ? null : trimmed;
    }
}
