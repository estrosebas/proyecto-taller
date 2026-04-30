package com.programa.AutoGuest.service;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.programa.AutoGuest.dto.request.VehicleRequest;
import com.programa.AutoGuest.entity.enums.FuelType;
import com.programa.AutoGuest.mapper.VehicleResponseMapper;
import com.programa.AutoGuest.repository.CustomerRepository;
import com.programa.AutoGuest.repository.VehicleModelRepository;
import com.programa.AutoGuest.repository.VehicleRepository;
import com.programa.AutoGuest.repository.WorkOrderRepository;
import org.junit.jupiter.api.Test;

class VehicleServiceTest {

    @Test
    void createRejectsDuplicatePlateIgnoringCase() {
        VehicleRepository vehicleRepository = mock(VehicleRepository.class);
        VehicleService vehicleService = new VehicleService(
            vehicleRepository,
            mock(CustomerRepository.class),
            mock(VehicleModelRepository.class),
            mock(WorkOrderRepository.class),
            new VehicleResponseMapper()
        );
        VehicleRequest request = new VehicleRequest(
            1L,
            2L,
            "abc-123",
            null,
            "Rojo",
            2024,
            12000,
            FuelType.GASOLINE,
            null,
            null
        );

        when(vehicleRepository.existsByPlateIgnoreCase("abc-123")).thenReturn(true);

        assertThatThrownBy(() -> vehicleService.create(request))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("Ya existe un vehiculo registrado");
    }

    @Test
    void deleteRejectsVehicleWithMaintenanceOrders() {
        WorkOrderRepository workOrderRepository = mock(WorkOrderRepository.class);
        VehicleService vehicleService = new VehicleService(
            mock(VehicleRepository.class),
            mock(CustomerRepository.class),
            mock(VehicleModelRepository.class),
            workOrderRepository,
            new VehicleResponseMapper()
        );

        when(workOrderRepository.existsByVehicleId(4L)).thenReturn(true);

        assertThatThrownBy(() -> vehicleService.deleteById(4L))
            .isInstanceOf(IllegalStateException.class)
            .hasMessageContaining("ordenes de mantenimiento");
    }
}
