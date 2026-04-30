package com.programa.AutoGuest.service;

import com.programa.AutoGuest.dto.WarehouseResponse;
import com.programa.AutoGuest.dto.request.WarehouseRequest;
import com.programa.AutoGuest.entity.Branch;
import com.programa.AutoGuest.entity.Warehouse;
import com.programa.AutoGuest.mapper.OrganizationResponseMapper;
import com.programa.AutoGuest.repository.BranchRepository;
import com.programa.AutoGuest.repository.WarehouseRepository;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WarehouseService extends AbstractCrudService<Warehouse, Long> {

    private final WarehouseRepository repository;
    private final BranchRepository branchRepository;
    private final OrganizationResponseMapper mapper;

    public WarehouseService(
        WarehouseRepository repository,
        BranchRepository branchRepository,
        OrganizationResponseMapper mapper
    ) {
        super(repository);
        this.repository = repository;
        this.branchRepository = branchRepository;
        this.mapper = mapper;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Warehouse> findAll(Pageable pageable) {
        return repository.findAllByOrderByNameAsc(pageable);
    }

    @Transactional(readOnly = true)
    public Page<WarehouseResponse> findAllResponses(Pageable pageable) {
        return repository.findAllByOrderByNameAsc(pageable).map(mapper::toWarehouseResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Warehouse> findById(Long id) {
        return repository.findDetailedById(id);
    }

    @Transactional(readOnly = true)
    public Optional<WarehouseResponse> findResponseById(Long id) {
        return repository.findDetailedById(id).map(mapper::toWarehouseResponse);
    }

    @Transactional
    public WarehouseResponse create(WarehouseRequest request) {
        return mapper.toWarehouseResponse(save(toEntity(new Warehouse(), request)));
    }

    @Transactional
    public WarehouseResponse update(Long id, WarehouseRequest request) {
        Warehouse warehouse = getById(id);
        return mapper.toWarehouseResponse(save(toEntity(warehouse, request)));
    }

    private Warehouse toEntity(Warehouse warehouse, WarehouseRequest request) {
        warehouse.setBranch(resolveBranch(request.branchId()));
        warehouse.setName(trim(request.name()));
        warehouse.setDescription(trimToNull(request.description()));
        warehouse.setActive(request.active() != null ? request.active() : true);
        return warehouse;
    }

    private Branch resolveBranch(Long branchId) {
        if (branchId == null) {
            return null;
        }

        return branchRepository.findById(branchId)
            .orElseThrow(() -> new IllegalArgumentException("Sucursal no encontrada para el almacen."));
    }

    private String trim(String value) {
        return value != null ? value.trim() : null;
    }

    private String trimToNull(String value) {
        String trimmed = trim(value);
        return trimmed == null || trimmed.isBlank() ? null : trimmed;
    }
}
