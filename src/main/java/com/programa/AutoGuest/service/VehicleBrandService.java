package com.programa.AutoGuest.service;

import com.programa.AutoGuest.mapper.VehicleResponseMapper;
import com.programa.AutoGuest.dto.VehicleBrandResponse;
import com.programa.AutoGuest.dto.request.VehicleBrandRequest;
import com.programa.AutoGuest.entity.VehicleBrand;
import com.programa.AutoGuest.repository.VehicleBrandRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class VehicleBrandService extends AbstractCrudService<VehicleBrand, Long> {

    private final VehicleBrandRepository repository;
    private final VehicleResponseMapper mapper;

    public VehicleBrandService(VehicleBrandRepository repository, VehicleResponseMapper mapper) {
        super(repository);
        this.repository = repository;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public Page<VehicleBrandResponse> findAllResponses(Pageable pageable) {
        return repository.findAll(pageable).map(mapper::toVehicleBrandResponse);
    }

    @Transactional(readOnly = true)
    public java.util.Optional<VehicleBrandResponse> findResponseById(Long id) {
        return repository.findById(id).map(mapper::toVehicleBrandResponse);
    }

    @Transactional
    public VehicleBrandResponse create(VehicleBrandRequest request) {
        VehicleBrand brand = new VehicleBrand();
        applyRequest(brand, request);
        return mapper.toVehicleBrandResponse(repository.save(brand));
    }

    @Transactional
    public VehicleBrandResponse update(Long id, VehicleBrandRequest request) {
        VehicleBrand brand = getById(id);
        applyRequest(brand, request);
        return mapper.toVehicleBrandResponse(repository.save(brand));
    }

    private void applyRequest(VehicleBrand brand, VehicleBrandRequest request) {
        brand.setName(trimToNull(request.name()));
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }

        String trimmed = value.trim();
        return trimmed.isBlank() ? null : trimmed;
    }
}
