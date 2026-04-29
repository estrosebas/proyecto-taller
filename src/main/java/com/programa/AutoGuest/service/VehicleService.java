package com.programa.AutoGuest.service;

import com.programa.AutoGuest.dto.request.VehicleRequest;
import com.programa.AutoGuest.entity.Customer;
import com.programa.AutoGuest.entity.Vehicle;
import com.programa.AutoGuest.entity.VehicleModel;
import com.programa.AutoGuest.repository.CustomerRepository;
import com.programa.AutoGuest.repository.VehicleModelRepository;
import com.programa.AutoGuest.repository.VehicleRepository;
import com.programa.AutoGuest.repository.WorkOrderRepository;
import java.time.Year;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class VehicleService extends AbstractCrudService<Vehicle, Long> {

    private final VehicleRepository repository;
    private final CustomerRepository customerRepository;
    private final VehicleModelRepository vehicleModelRepository;
    private final WorkOrderRepository workOrderRepository;

    public VehicleService(
        VehicleRepository repository,
        CustomerRepository customerRepository,
        VehicleModelRepository vehicleModelRepository,
        WorkOrderRepository workOrderRepository
    ) {
        super(repository);
        this.repository = repository;
        this.customerRepository = customerRepository;
        this.vehicleModelRepository = vehicleModelRepository;
        this.workOrderRepository = workOrderRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Vehicle> findAll() {
        return repository.findAllByOrderByPlate();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Vehicle> findAll(Pageable pageable) {
        return repository.findAllByOrderByPlate(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Vehicle> findById(Long id) {
        return repository.findDetailedById(id);
    }

    @Override
    @Transactional
    public Vehicle save(Vehicle entity) {
        validatePlate(entity);
        Customer customer = resolveCustomer(entity);
        VehicleModel model = resolveModel(entity);

        entity.setPlate(entity.getPlate().trim().toUpperCase());
        entity.setCustomer(customer);
        entity.setModel(model);

        return repository.save(entity);
    }

    @Transactional(readOnly = true)
    public List<Vehicle> search(String term) {
        return repository.search(term != null ? term.trim() : null);
    }

    @Transactional(readOnly = true)
    public Page<Vehicle> search(String term, Pageable pageable) {
        return repository.search(term != null ? term.trim() : null, pageable);
    }

    @Transactional(readOnly = true)
    public List<Vehicle> findByCustomerId(Long customerId) {
        return repository.findByCustomerIdOrderByPlate(customerId);
    }

    @Transactional
    public Vehicle create(VehicleRequest request) {
        return save(toEntity(new Vehicle(), request));
    }

    @Transactional
    public Vehicle update(Long id, VehicleRequest request) {
        Vehicle vehicle = getById(id);
        return save(toEntity(vehicle, request));
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        if (workOrderRepository.existsByVehicleId(id)) {
            throw new IllegalStateException("No se puede eliminar un vehiculo con ordenes de mantenimiento registradas.");
        }

        super.deleteById(id);
    }

    private void validatePlate(Vehicle entity) {
        if (entity.getPlate() == null || entity.getPlate().isBlank()) {
            throw new IllegalArgumentException("La placa del vehiculo es obligatoria.");
        }

        String plate = entity.getPlate().trim();
        boolean exists = entity.getId() == null
            ? repository.existsByPlateIgnoreCase(plate)
            : repository.existsByPlateIgnoreCaseAndIdNot(plate, entity.getId());

        if (exists) {
            throw new IllegalArgumentException("Ya existe un vehiculo registrado con la placa: " + plate);
        }
    }

    private Customer resolveCustomer(Vehicle entity) {
        if (entity.getCustomer() == null || entity.getCustomer().getId() == null) {
            throw new IllegalArgumentException("No se puede registrar un vehiculo sin cliente.");
        }

        return customerRepository.findById(entity.getCustomer().getId())
            .orElseThrow(() -> new IllegalArgumentException("Cliente no encontrado para el vehiculo."));
    }

    private VehicleModel resolveModel(Vehicle entity) {
        if (entity.getModel() == null || entity.getModel().getId() == null) {
            throw new IllegalArgumentException("No se puede registrar un vehiculo sin modelo.");
        }

        return vehicleModelRepository.findById(entity.getModel().getId())
            .orElseThrow(() -> new IllegalArgumentException("Modelo de vehiculo no encontrado."));
    }

    private Vehicle toEntity(Vehicle vehicle, VehicleRequest request) {
        Customer customer = new Customer();
        customer.setId(request.customerId());
        VehicleModel model = new VehicleModel();
        model.setId(request.modelId());

        vehicle.setCustomer(customer);
        vehicle.setModel(model);
        vehicle.setPlate(trim(request.plate()));
        vehicle.setVin(trimToNull(request.vin()));
        vehicle.setColor(trimToNull(request.color()));
        vehicle.setManufactureYear(request.manufactureYear());
        vehicle.setMileage(request.mileage());
        vehicle.setFuelType(request.fuelType());
        vehicle.setEngineNumber(trimToNull(request.engineNumber()));
        vehicle.setNotes(trimToNull(request.notes()));

        validateVehicleData(vehicle);
        return vehicle;
    }

    private void validateVehicleData(Vehicle vehicle) {
        Integer manufactureYear = vehicle.getManufactureYear();
        if (manufactureYear != null && manufactureYear > Year.now().getValue() + 1) {
            throw new IllegalArgumentException("El anio del vehiculo no puede ser mayor al siguiente anio.");
        }
    }

    private String trim(String value) {
        return value != null ? value.trim() : null;
    }

    private String trimToNull(String value) {
        String trimmed = trim(value);
        return trimmed == null || trimmed.isBlank() ? null : trimmed;
    }
}
