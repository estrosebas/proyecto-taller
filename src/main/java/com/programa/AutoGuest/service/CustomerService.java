package com.programa.AutoGuest.service;

import com.programa.AutoGuest.dto.CustomerResponse;
import com.programa.AutoGuest.dto.VehicleResponse;
import com.programa.AutoGuest.dto.request.CustomerRequest;
import com.programa.AutoGuest.entity.Customer;
import com.programa.AutoGuest.entity.Vehicle;
import com.programa.AutoGuest.mapper.CustomerResponseMapper;
import com.programa.AutoGuest.mapper.VehicleResponseMapper;
import com.programa.AutoGuest.repository.CustomerRepository;
import com.programa.AutoGuest.repository.VehicleRepository;
import com.programa.AutoGuest.repository.WorkOrderRepository;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CustomerService extends AbstractCrudService<Customer, Long> {

    private final CustomerRepository repository;
    private final VehicleRepository vehicleRepository;
    private final WorkOrderRepository workOrderRepository;
    private final CustomerResponseMapper customerMapper;
    private final VehicleResponseMapper vehicleMapper;

    public CustomerService(
        CustomerRepository repository,
        VehicleRepository vehicleRepository,
        WorkOrderRepository workOrderRepository,
        CustomerResponseMapper customerMapper,
        VehicleResponseMapper vehicleMapper
    ) {
        super(repository);
        this.repository = repository;
        this.vehicleRepository = vehicleRepository;
        this.workOrderRepository = workOrderRepository;
        this.customerMapper = customerMapper;
        this.vehicleMapper = vehicleMapper;
    }

    @Transactional(readOnly = true)
    public Page<CustomerResponse> findAllResponses(Pageable pageable) {
        return repository.findAll(pageable).map(customerMapper::toCustomerResponse);
    }

    @Transactional(readOnly = true)
    public java.util.Optional<CustomerResponse> findResponseById(Long id) {
        return repository.findById(id).map(customerMapper::toCustomerResponse);
    }

    @Transactional(readOnly = true)
    public List<Customer> search(String term) {
        return repository.search(term != null ? term.trim() : null);
    }

    @Transactional(readOnly = true)
    public Page<Customer> search(String term, Pageable pageable) {
        return repository.search(term != null ? term.trim() : null, pageable);
    }

    @Transactional(readOnly = true)
    public Page<CustomerResponse> searchResponses(String term, Pageable pageable) {
        return repository.search(term != null ? term.trim() : null, pageable)
            .map(customerMapper::toCustomerResponse);
    }

    @Transactional(readOnly = true)
    public List<Vehicle> findVehicles(Long customerId) {
        getById(customerId);
        return vehicleRepository.findByCustomerIdOrderByPlate(customerId);
    }

    @Transactional(readOnly = true)
    public Page<Vehicle> findVehicles(Long customerId, Pageable pageable) {
        getById(customerId);
        return vehicleRepository.findByCustomerIdOrderByPlate(customerId, pageable);
    }

    @Transactional(readOnly = true)
    public Page<VehicleResponse> findVehicleResponses(Long customerId, Pageable pageable) {
        getById(customerId);
        return vehicleRepository.findByCustomerIdOrderByPlate(customerId, pageable)
            .map(vehicleMapper::toVehicleResponse);
    }

    @Transactional
    public CustomerResponse create(CustomerRequest request) {
        return customerMapper.toCustomerResponse(save(toEntity(new Customer(), request)));
    }

    @Transactional
    public CustomerResponse update(Long id, CustomerRequest request) {
        Customer customer = getById(id);
        return customerMapper.toCustomerResponse(save(toEntity(customer, request)));
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        if (vehicleRepository.existsByCustomerId(id) || workOrderRepository.existsByCustomerId(id)) {
            throw new IllegalStateException("No se puede eliminar un cliente con vehiculos u ordenes registradas.");
        }

        super.deleteById(id);
    }

    private Customer toEntity(Customer customer, CustomerRequest request) {
        customer.setFirstName(trim(request.firstName()));
        customer.setLastName(trim(request.lastName()));
        customer.setDocumentNumber(trimToNull(request.documentNumber()));
        customer.setPhone(trim(request.phone()));
        customer.setEmail(trim(request.email()).toLowerCase());
        customer.setAddress(trimToNull(request.address()));
        customer.setBirthDate(request.birthDate());
        customer.setActive(request.active() != null ? request.active() : true);
        customer.setNotes(trimToNull(request.notes()));
        return customer;
    }

    private String trim(String value) {
        return value != null ? value.trim() : null;
    }

    private String trimToNull(String value) {
        String trimmed = trim(value);
        return trimmed == null || trimmed.isBlank() ? null : trimmed;
    }
}
