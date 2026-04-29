package com.programa.AutoGuest.service;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.programa.AutoGuest.repository.CustomerRepository;
import com.programa.AutoGuest.repository.VehicleRepository;
import com.programa.AutoGuest.repository.WorkOrderRepository;
import org.junit.jupiter.api.Test;

class CustomerServiceTest {

    @Test
    void deleteRejectsCustomerWithVehicles() {
        VehicleRepository vehicleRepository = mock(VehicleRepository.class);
        CustomerService customerService = new CustomerService(
            mock(CustomerRepository.class),
            vehicleRepository,
            mock(WorkOrderRepository.class)
        );

        when(vehicleRepository.existsByCustomerId(1L)).thenReturn(true);

        assertThatThrownBy(() -> customerService.deleteById(1L))
            .isInstanceOf(IllegalStateException.class)
            .hasMessageContaining("cliente con vehiculos");
    }
}
