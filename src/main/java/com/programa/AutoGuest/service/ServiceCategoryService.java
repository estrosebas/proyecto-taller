package com.programa.AutoGuest.service;

import com.programa.AutoGuest.mapper.CatalogResponseMapper;
import com.programa.AutoGuest.dto.ServiceCategoryResponse;
import com.programa.AutoGuest.dto.request.ServiceCategoryRequest;
import com.programa.AutoGuest.entity.ServiceCategory;
import com.programa.AutoGuest.repository.ServiceCategoryRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ServiceCategoryService extends AbstractCrudService<ServiceCategory, Long> {

    private final ServiceCategoryRepository repository;
    private final CatalogResponseMapper mapper;

    public ServiceCategoryService(ServiceCategoryRepository repository, CatalogResponseMapper mapper) {
        super(repository);
        this.repository = repository;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public Page<ServiceCategoryResponse> findAllResponses(Pageable pageable) {
        return repository.findAll(pageable).map(mapper::toServiceCategoryResponse);
    }

    @Transactional(readOnly = true)
    public java.util.Optional<ServiceCategoryResponse> findResponseById(Long id) {
        return repository.findById(id).map(mapper::toServiceCategoryResponse);
    }

    @Transactional
    public ServiceCategoryResponse create(ServiceCategoryRequest request) {
        ServiceCategory category = new ServiceCategory();
        applyRequest(category, request);
        return mapper.toServiceCategoryResponse(repository.save(category));
    }

    @Transactional
    public ServiceCategoryResponse update(Long id, ServiceCategoryRequest request) {
        ServiceCategory category = getById(id);
        applyRequest(category, request);
        return mapper.toServiceCategoryResponse(repository.save(category));
    }

    private void applyRequest(ServiceCategory category, ServiceCategoryRequest request) {
        category.setName(trimToNull(request.name()));
        category.setDescription(trimToNull(request.description()));
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }

        String trimmed = value.trim();
        return trimmed.isBlank() ? null : trimmed;
    }
}
