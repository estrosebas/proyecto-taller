package com.programa.AutoGuest.service;

import com.programa.AutoGuest.mapper.VehicleResponseMapper;
import com.programa.AutoGuest.dto.VehicleModelResponse;
import com.programa.AutoGuest.dto.request.VehicleModelRequest;
import com.programa.AutoGuest.entity.VehicleBrand;
import com.programa.AutoGuest.entity.VehicleModel;
import com.programa.AutoGuest.repository.VehicleBrandRepository;
import com.programa.AutoGuest.repository.VehicleModelRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class VehicleModelService extends AbstractCrudService<VehicleModel, Long> {

    private final VehicleModelRepository repository;
    private final VehicleBrandRepository vehicleBrandRepository;
    private final VehicleResponseMapper mapper;

    public VehicleModelService(
        VehicleModelRepository repository,
        VehicleBrandRepository vehicleBrandRepository,
        VehicleResponseMapper mapper
    ) {
        super(repository);
        this.repository = repository;
        this.vehicleBrandRepository = vehicleBrandRepository;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public Page<VehicleModelResponse> findAllResponses(Pageable pageable) {
        return repository.findAll(pageable).map(mapper::toVehicleModelResponse);
    }

    @Transactional(readOnly = true)
    public java.util.Optional<VehicleModelResponse> findResponseById(Long id) {
        return repository.findById(id).map(mapper::toVehicleModelResponse);
    }

    @Transactional
    public VehicleModelResponse create(VehicleModelRequest request) {
        VehicleModel model = new VehicleModel();
        applyRequest(model, request);
        return mapper.toVehicleModelResponse(repository.save(model));
    }

    @Transactional
    public VehicleModelResponse update(Long id, VehicleModelRequest request) {
        VehicleModel model = getById(id);
        applyRequest(model, request);
        return mapper.toVehicleModelResponse(repository.save(model));
    }

    private void applyRequest(VehicleModel model, VehicleModelRequest request) {
        validateYearRange(request.yearFrom(), request.yearTo());
        model.setBrand(resolveBrand(request.brandId()));
        model.setName(trimToNull(request.name()));
        model.setYearFrom(request.yearFrom());
        model.setYearTo(request.yearTo());
    }

    private VehicleBrand resolveBrand(Long brandId) {
        return vehicleBrandRepository.findById(brandId)
            .orElseThrow(() -> new IllegalArgumentException("Marca de vehiculo no encontrada."));
    }

    private void validateYearRange(Integer yearFrom, Integer yearTo) {
        if (yearFrom != null && yearTo != null && yearTo < yearFrom) {
            throw new IllegalArgumentException("El anio final no puede ser menor al anio inicial.");
        }
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }

        String trimmed = value.trim();
        return trimmed.isBlank() ? null : trimmed;
    }
}
