package com.programa.AutoGuest.service;

import com.programa.AutoGuest.mapper.OrganizationResponseMapper;
import com.programa.AutoGuest.dto.BranchResponse;
import com.programa.AutoGuest.dto.request.BranchRequest;
import com.programa.AutoGuest.entity.Branch;
import com.programa.AutoGuest.repository.BranchRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BranchService extends AbstractCrudService<Branch, Long> {

    private final BranchRepository repository;
    private final OrganizationResponseMapper mapper;

    public BranchService(BranchRepository repository, OrganizationResponseMapper mapper) {
        super(repository);
        this.repository = repository;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public Page<BranchResponse> findAllResponses(Pageable pageable) {
        return repository.findAll(pageable).map(mapper::toBranchResponse);
    }

    @Transactional(readOnly = true)
    public java.util.Optional<BranchResponse> findResponseById(Long id) {
        return repository.findById(id).map(mapper::toBranchResponse);
    }

    @Transactional
    public BranchResponse create(BranchRequest request) {
        Branch branch = new Branch();
        applyRequest(branch, request);
        return mapper.toBranchResponse(repository.save(branch));
    }

    @Transactional
    public BranchResponse update(Long id, BranchRequest request) {
        Branch branch = getById(id);
        applyRequest(branch, request);
        return mapper.toBranchResponse(repository.save(branch));
    }

    private void applyRequest(Branch branch, BranchRequest request) {
        branch.setName(trimToNull(request.name()));
        branch.setAddress(trimToNull(request.address()));
        branch.setCity(trimToNull(request.city()));
        branch.setPhone(trimToNull(request.phone()));
        branch.setEmail(trimToNull(request.email()));
        branch.setActive(request.active() != null ? request.active() : true);
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }

        String trimmed = value.trim();
        return trimmed.isBlank() ? null : trimmed;
    }
}
