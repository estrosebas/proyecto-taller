package com.programa.AutoGuest.service;

import com.programa.AutoGuest.mapper.CatalogResponseMapper;
import com.programa.AutoGuest.dto.ServiceResponse;
import com.programa.AutoGuest.dto.request.ServiceRequest;
import com.programa.AutoGuest.entity.Service;
import com.programa.AutoGuest.entity.ServiceCategory;
import com.programa.AutoGuest.repository.ServiceRepository;
import com.programa.AutoGuest.repository.ServiceCategoryRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;

@org.springframework.stereotype.Service
public class ServiceService extends AbstractCrudService<Service, Long> {

    private final ServiceRepository repository;
    private final ServiceCategoryRepository serviceCategoryRepository;
    private final CatalogResponseMapper mapper;

    public ServiceService(
        ServiceRepository repository,
        ServiceCategoryRepository serviceCategoryRepository,
        CatalogResponseMapper mapper
    ) {
        super(repository);
        this.repository = repository;
        this.serviceCategoryRepository = serviceCategoryRepository;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public Page<ServiceResponse> findAllResponses(Pageable pageable) {
        return repository.findAll(pageable).map(mapper::toServiceResponse);
    }

    @Transactional(readOnly = true)
    public java.util.Optional<ServiceResponse> findResponseById(Long id) {
        return repository.findById(id).map(mapper::toServiceResponse);
    }

    @Transactional
    public ServiceResponse create(ServiceRequest request) {
        Service service = new Service();
        applyRequest(service, request);
        return mapper.toServiceResponse(repository.save(service));
    }

    @Transactional
    public ServiceResponse update(Long id, ServiceRequest request) {
        Service service = getById(id);
        applyRequest(service, request);
        return mapper.toServiceResponse(repository.save(service));
    }

    private void applyRequest(Service service, ServiceRequest request) {
        service.setCategory(resolveCategory(request.categoryId()));
        service.setName(trimToNull(request.name()));
        service.setDescription(trimToNull(request.description()));
        service.setBasePrice(request.basePrice());
        service.setEstimatedMinutes(request.estimatedMinutes());
        service.setActive(request.active() != null ? request.active() : true);
    }

    private ServiceCategory resolveCategory(Long categoryId) {
        return serviceCategoryRepository.findById(categoryId)
            .orElseThrow(() -> new IllegalArgumentException("Categoria de servicio no encontrada."));
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }

        String trimmed = value.trim();
        return trimmed.isBlank() ? null : trimmed;
    }
}
