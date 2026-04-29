package com.programa.AutoGuest.service;

import com.programa.AutoGuest.dto.request.WarehouseRequest;
import com.programa.AutoGuest.entity.Branch;
import com.programa.AutoGuest.entity.Warehouse;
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

    public WarehouseService(WarehouseRepository repository, BranchRepository branchRepository) {
        super(repository);
        this.repository = repository;
        this.branchRepository = branchRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Warehouse> findAll(Pageable pageable) {
        return repository.findAllByOrderByNameAsc(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Warehouse> findById(Long id) {
        return repository.findDetailedById(id);
    }

    @Transactional
    public Warehouse create(WarehouseRequest request) {
        return save(toEntity(new Warehouse(), request));
    }

    @Transactional
    public Warehouse update(Long id, WarehouseRequest request) {
        Warehouse warehouse = getById(id);
        return save(toEntity(warehouse, request));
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
