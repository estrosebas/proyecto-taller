package com.programa.AutoGuest.service;

import com.programa.AutoGuest.mapper.WorkOrderResponseMapper;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.programa.AutoGuest.dto.DashboardSummaryResponse;
import com.programa.AutoGuest.entity.Customer;
import com.programa.AutoGuest.entity.Vehicle;
import com.programa.AutoGuest.entity.VehicleBrand;
import com.programa.AutoGuest.entity.VehicleModel;
import com.programa.AutoGuest.entity.WorkOrder;
import com.programa.AutoGuest.entity.enums.WorkOrderStatus;
import com.programa.AutoGuest.repository.CustomerRepository;
import com.programa.AutoGuest.repository.VehicleRepository;
import com.programa.AutoGuest.repository.WorkOrderRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;

class DashboardServiceTest {

    @Test
    void getSummaryUsesRealRepositoryCountsAndRecentServices() {
        VehicleRepository vehicleRepository = mock(VehicleRepository.class);
        CustomerRepository customerRepository = mock(CustomerRepository.class);
        WorkOrderRepository workOrderRepository = mock(WorkOrderRepository.class);
        DashboardService dashboardService = new DashboardService(
            vehicleRepository,
            customerRepository,
            workOrderRepository,
            new WorkOrderResponseMapper()
        );
        WorkOrder workOrder = workOrder();

        when(vehicleRepository.count()).thenReturn(8L);
        when(customerRepository.countActiveWithActivity()).thenReturn(5L);
        when(workOrderRepository.countByStatusIn(List.of(WorkOrderStatus.PENDING, WorkOrderStatus.IN_PROGRESS))).thenReturn(3L);
        when(workOrderRepository.countByStatus(WorkOrderStatus.COMPLETED)).thenReturn(12L);
        when(workOrderRepository.findTop10ByOrderByReceptionDateDesc()).thenReturn(List.of(workOrder));

        DashboardSummaryResponse summary = dashboardService.getSummary();

        assertThat(summary.registeredVehicles()).isEqualTo(8);
        assertThat(summary.activeCustomers()).isEqualTo(5);
        assertThat(summary.pendingServices()).isEqualTo(3);
        assertThat(summary.completedServices()).isEqualTo(12);
        assertThat(summary.recentServices()).hasSize(1);
        assertThat(summary.recentServices().getFirst().orderNumber()).isEqualTo("ORD-001");
        assertThat(summary.recentServices().getFirst().vehicle()).isEqualTo("Toyota Corolla");
    }

    private WorkOrder workOrder() {
        Customer customer = new Customer();
        customer.setFirstName("Juan");
        customer.setLastName("Perez");

        VehicleBrand brand = new VehicleBrand();
        brand.setName("Toyota");

        VehicleModel model = new VehicleModel();
        model.setName("Corolla");
        model.setBrand(brand);

        Vehicle vehicle = new Vehicle();
        vehicle.setPlate("ABC-123");
        vehicle.setModel(model);
        vehicle.setCustomer(customer);

        WorkOrder workOrder = new WorkOrder();
        workOrder.setOrderNumber("ORD-001");
        workOrder.setVehicle(vehicle);
        workOrder.setCustomer(customer);
        workOrder.setReceptionDate(LocalDateTime.of(2026, 4, 28, 9, 0));
        workOrder.setStatus(WorkOrderStatus.IN_PROGRESS);
        return workOrder;
    }
}
