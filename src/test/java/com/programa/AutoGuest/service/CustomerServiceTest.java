package com.programa.AutoGuest.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.programa.AutoGuest.entity.Customer;
import com.programa.AutoGuest.mapper.CustomerResponseMapper;
import com.programa.AutoGuest.mapper.VehicleResponseMapper;
import com.programa.AutoGuest.repository.CustomerRepository;
import com.programa.AutoGuest.repository.VehicleRepository;
import com.programa.AutoGuest.repository.WorkOrderRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class CustomerServiceTest {

    @Test
    void deleteRejectsCustomerWithVehicles() {
        VehicleRepository vehicleRepository = mock(VehicleRepository.class);
        CustomerService customerService = new CustomerService(
            mock(CustomerRepository.class),
            vehicleRepository,
            mock(WorkOrderRepository.class),
            new CustomerResponseMapper(),
            new VehicleResponseMapper()
        );

        when(vehicleRepository.existsByCustomerId(1L)).thenReturn(true);

        assertThatThrownBy(() -> customerService.deleteById(1L))
            .isInstanceOf(IllegalStateException.class)
            .hasMessageContaining("cliente con vehiculos");
    }

    @Test
    void deleteReleasesUniqueDocumentBeforeSoftDelete() {
        CustomerRepository customerRepository = mock(CustomerRepository.class);
        VehicleRepository vehicleRepository = mock(VehicleRepository.class);
        WorkOrderRepository workOrderRepository = mock(WorkOrderRepository.class);
        CustomerService customerService = new CustomerService(
            customerRepository,
            vehicleRepository,
            workOrderRepository,
            new CustomerResponseMapper(),
            new VehicleResponseMapper()
        );
        Customer customer = new Customer();
        customer.setId(42L);
        customer.setDocumentNumber("DNI123456");

        when(vehicleRepository.existsByCustomerId(42L)).thenReturn(false);
        when(workOrderRepository.existsByCustomerId(42L)).thenReturn(false);
        when(customerRepository.findById(42L)).thenReturn(Optional.of(customer));
        when(customerRepository.save(any(Customer.class))).thenAnswer(invocation -> invocation.getArgument(0));

        customerService.deleteById(42L);

        assertThat(customer.getDeletedAt()).isNotNull();
        assertThat(customer.getDocumentNumber()).startsWith("DNI123456~d");
    }
}
