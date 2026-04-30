package com.programa.AutoGuest.service;

import com.programa.AutoGuest.mapper.CatalogResponseMapper;
import com.programa.AutoGuest.dto.SupplierResponse;
import com.programa.AutoGuest.dto.request.SupplierRequest;
import com.programa.AutoGuest.entity.Supplier;
import com.programa.AutoGuest.repository.SupplierRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SupplierService extends AbstractCrudService<Supplier, Long> {

    private final SupplierRepository repository;
    private final CatalogResponseMapper mapper;

    public SupplierService(SupplierRepository repository, CatalogResponseMapper mapper) {
        super(repository);
        this.repository = repository;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public Page<SupplierResponse> findAllResponses(Pageable pageable) {
        return repository.findAll(pageable).map(mapper::toSupplierResponse);
    }

    @Transactional(readOnly = true)
    public java.util.Optional<SupplierResponse> findResponseById(Long id) {
        return repository.findById(id).map(mapper::toSupplierResponse);
    }

    @Transactional
    public SupplierResponse create(SupplierRequest request) {
        Supplier supplier = new Supplier();
        applyRequest(supplier, request);
        return mapper.toSupplierResponse(repository.save(supplier));
    }

    @Transactional
    public SupplierResponse update(Long id, SupplierRequest request) {
        Supplier supplier = getById(id);
        applyRequest(supplier, request);
        return mapper.toSupplierResponse(repository.save(supplier));
    }

    private void applyRequest(Supplier supplier, SupplierRequest request) {
        supplier.setBusinessName(trimToNull(request.businessName()));
        supplier.setRuc(trimToNull(request.ruc()));
        supplier.setContactName(trimToNull(request.contactName()));
        supplier.setPhone(trimToNull(request.phone()));
        supplier.setEmail(trimToNull(request.email()));
        supplier.setAddress(trimToNull(request.address()));
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }

        String trimmed = value.trim();
        return trimmed.isBlank() ? null : trimmed;
    }
}
