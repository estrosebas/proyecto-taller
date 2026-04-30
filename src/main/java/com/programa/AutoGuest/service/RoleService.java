package com.programa.AutoGuest.service;

import com.programa.AutoGuest.mapper.UserResponseMapper;
import com.programa.AutoGuest.dto.RoleResponse;
import com.programa.AutoGuest.dto.request.RoleRequest;
import com.programa.AutoGuest.entity.Role;
import com.programa.AutoGuest.repository.RoleRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RoleService extends AbstractCrudService<Role, Long> {

    private final RoleRepository repository;
    private final UserResponseMapper mapper;

    public RoleService(RoleRepository repository, UserResponseMapper mapper) {
        super(repository);
        this.repository = repository;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public Page<RoleResponse> findAllResponses(Pageable pageable) {
        return repository.findAll(pageable).map(mapper::toRoleResponse);
    }

    @Transactional(readOnly = true)
    public java.util.Optional<RoleResponse> findResponseById(Long id) {
        return repository.findById(id).map(mapper::toRoleResponse);
    }

    @Transactional
    public RoleResponse create(RoleRequest request) {
        Role role = new Role();
        applyRequest(role, request);
        return mapper.toRoleResponse(repository.save(role));
    }

    @Transactional
    public RoleResponse update(Long id, RoleRequest request) {
        Role role = getById(id);
        applyRequest(role, request);
        return mapper.toRoleResponse(repository.save(role));
    }

    private void applyRequest(Role role, RoleRequest request) {
        role.setName(trimToNull(request.name()));
        role.setDescription(trimToNull(request.description()));
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }

        String trimmed = value.trim();
        return trimmed.isBlank() ? null : trimmed;
    }
}
