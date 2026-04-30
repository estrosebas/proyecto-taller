package com.programa.AutoGuest.service;

import com.programa.AutoGuest.mapper.AppointmentResponseMapper;
import com.programa.AutoGuest.dto.AppointmentResponse;
import com.programa.AutoGuest.dto.request.AppointmentRequest;
import com.programa.AutoGuest.entity.Appointment;
import com.programa.AutoGuest.entity.Branch;
import com.programa.AutoGuest.entity.Customer;
import com.programa.AutoGuest.entity.User;
import com.programa.AutoGuest.entity.Vehicle;
import com.programa.AutoGuest.entity.enums.AppointmentStatus;
import com.programa.AutoGuest.repository.AppointmentRepository;
import com.programa.AutoGuest.repository.BranchRepository;
import com.programa.AutoGuest.repository.CustomerRepository;
import com.programa.AutoGuest.repository.ServiceRepository;
import com.programa.AutoGuest.repository.UserRepository;
import com.programa.AutoGuest.repository.VehicleRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AppointmentService extends AbstractCrudService<Appointment, Long> {

    private final AppointmentRepository repository;
    private final BranchRepository branchRepository;
    private final CustomerRepository customerRepository;
    private final VehicleRepository vehicleRepository;
    private final ServiceRepository serviceRepository;
    private final UserRepository userRepository;
    private final AppointmentResponseMapper mapper;

    public AppointmentService(
        AppointmentRepository repository,
        BranchRepository branchRepository,
        CustomerRepository customerRepository,
        VehicleRepository vehicleRepository,
        ServiceRepository serviceRepository,
        UserRepository userRepository,
        AppointmentResponseMapper mapper
    ) {
        super(repository);
        this.repository = repository;
        this.branchRepository = branchRepository;
        this.customerRepository = customerRepository;
        this.vehicleRepository = vehicleRepository;
        this.serviceRepository = serviceRepository;
        this.userRepository = userRepository;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public Page<AppointmentResponse> findAllResponses(Pageable pageable) {
        return repository.findAll(pageable).map(mapper::toAppointmentResponse);
    }

    @Transactional(readOnly = true)
    public java.util.Optional<AppointmentResponse> findResponseById(Long id) {
        return repository.findById(id).map(mapper::toAppointmentResponse);
    }

    @Transactional
    public AppointmentResponse create(AppointmentRequest request) {
        Appointment appointment = new Appointment();
        applyRequest(appointment, request);
        return mapper.toAppointmentResponse(repository.save(appointment));
    }

    @Transactional
    public AppointmentResponse update(Long id, AppointmentRequest request) {
        Appointment appointment = getById(id);
        applyRequest(appointment, request);
        return mapper.toAppointmentResponse(repository.save(appointment));
    }

    private void applyRequest(Appointment appointment, AppointmentRequest request) {
        validateTimes(request);

        Customer customer = resolveCustomer(request.customerId());
        Vehicle vehicle = resolveVehicle(request.vehicleId());
        validateVehicleOwner(customer, vehicle);

        appointment.setBranch(resolveBranch(request.branchId()));
        appointment.setCustomer(customer);
        appointment.setVehicle(vehicle);
        appointment.setService(resolveService(request.serviceId()));
        appointment.setAssignedUser(resolveUser(request.assignedUserId()));
        appointment.setScheduledDate(request.scheduledDate());
        appointment.setStartTime(request.startTime());
        appointment.setEndTime(request.endTime());
        appointment.setStatus(request.status() != null ? request.status() : AppointmentStatus.SCHEDULED);
        appointment.setReason(trimToNull(request.reason()));
        appointment.setNotes(trimToNull(request.notes()));
    }

    private Branch resolveBranch(Long branchId) {
        if (branchId == null) {
            return null;
        }

        return branchRepository.findById(branchId)
            .orElseThrow(() -> new IllegalArgumentException("Sucursal no encontrada."));
    }

    private Customer resolveCustomer(Long customerId) {
        return customerRepository.findById(customerId)
            .orElseThrow(() -> new IllegalArgumentException("Cliente no encontrado."));
    }

    private Vehicle resolveVehicle(Long vehicleId) {
        return vehicleRepository.findDetailedById(vehicleId)
            .orElseThrow(() -> new IllegalArgumentException("Vehiculo no encontrado."));
    }

    private com.programa.AutoGuest.entity.Service resolveService(Long serviceId) {
        if (serviceId == null) {
            return null;
        }

        return serviceRepository.findById(serviceId)
            .orElseThrow(() -> new IllegalArgumentException("Servicio no encontrado."));
    }

    private User resolveUser(Long userId) {
        if (userId == null) {
            return null;
        }

        return userRepository.findById(userId)
            .orElseThrow(() -> new IllegalArgumentException("Usuario asignado no encontrado."));
    }

    private void validateVehicleOwner(Customer customer, Vehicle vehicle) {
        if (vehicle.getCustomer() == null || !vehicle.getCustomer().getId().equals(customer.getId())) {
            throw new IllegalArgumentException("El vehiculo no pertenece al cliente indicado.");
        }
    }

    private void validateTimes(AppointmentRequest request) {
        if (request.endTime() != null && request.startTime() != null && !request.endTime().isAfter(request.startTime())) {
            throw new IllegalArgumentException("La hora de fin debe ser posterior a la hora de inicio.");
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
