package com.programa.AutoGuest.service;

import com.programa.AutoGuest.mapper.WorkOrderResponseMapper;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.programa.AutoGuest.dto.CustomerServiceCountResponse;
import com.programa.AutoGuest.dto.ReportSummaryResponse;
import com.programa.AutoGuest.dto.ServiceFrequencyResponse;
import com.programa.AutoGuest.dto.VehicleMaintenanceCountResponse;
import com.programa.AutoGuest.entity.Customer;
import com.programa.AutoGuest.entity.Vehicle;
import com.programa.AutoGuest.entity.WorkOrder;
import com.programa.AutoGuest.entity.enums.WorkOrderStatus;
import com.programa.AutoGuest.repository.CustomerRepository;
import com.programa.AutoGuest.repository.VehicleRepository;
import com.programa.AutoGuest.repository.WorkOrderRepository;
import com.programa.AutoGuest.repository.WorkOrderServiceItemRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.junit.jupiter.api.Test;

class ReportServiceTest {

    @Test
    void buildCreatesSummaryFromCompletedOrdersAndCommonServices() {
        WorkOrderRepository workOrderRepository = mock(WorkOrderRepository.class);
        WorkOrderServiceItemRepository itemRepository = mock(WorkOrderServiceItemRepository.class);
        CustomerRepository customerRepository = mock(CustomerRepository.class);
        VehicleRepository vehicleRepository = mock(VehicleRepository.class);
        ReportService reportService = new ReportService(
            workOrderRepository,
            itemRepository,
            customerRepository,
            vehicleRepository,
            new WorkOrderResponseMapper()
        );
        LocalDate from = LocalDate.of(2026, 4, 1);
        LocalDate to = LocalDate.of(2026, 4, 30);
        LocalDateTime fromDate = from.atStartOfDay();
        LocalDateTime toDate = to.atTime(23, 59, 59);
        WorkOrder workOrder = completedWorkOrder();

        when(workOrderRepository.findCompletedByCompletedAtBetween(WorkOrderStatus.COMPLETED, fromDate, toDate))
            .thenReturn(List.of(workOrder));
        when(itemRepository.findByWorkOrderIdIn(List.of(10L))).thenReturn(List.of());
        when(itemRepository.findMostFrequentServices(WorkOrderStatus.COMPLETED, fromDate, toDate))
            .thenReturn(List.of(new ServiceFrequencyResponse("Cambio de aceite", 4L)));
        when(workOrderRepository.countByStatusesBetween(List.of(WorkOrderStatus.PENDING, WorkOrderStatus.IN_PROGRESS), fromDate, toDate))
            .thenReturn(2L);
        when(workOrderRepository.sumIncomeByStatusAndCompletedAtBetween(WorkOrderStatus.COMPLETED, fromDate, toDate))
            .thenReturn(new BigDecimal("350.00"));
        when(customerRepository.count()).thenReturn(7L);
        when(vehicleRepository.count()).thenReturn(9L);
        when(workOrderRepository.findCustomersWithMostServices(
            WorkOrderStatus.COMPLETED,
            fromDate,
            toDate,
            PageRequest.of(0, 10)
        )).thenReturn(List.of(new CustomerServiceCountResponse("Carlos Lopez", 3L)));
        when(workOrderRepository.findVehiclesWithMostMaintenance(
            WorkOrderStatus.COMPLETED,
            fromDate,
            toDate,
            PageRequest.of(0, 10)
        )).thenReturn(List.of(new VehicleMaintenanceCountResponse("DEF-456", "Ford F-150", 2L)));

        ReportSummaryResponse report = reportService.build(from, to);

        assertThat(report.completedServices()).isEqualTo(1);
        assertThat(report.pendingServices()).isEqualTo(2);
        assertThat(report.totalIncome()).isEqualByComparingTo("350.00");
        assertThat(report.totalCustomers()).isEqualTo(7);
        assertThat(report.activeVehicles()).isEqualTo(9);
        assertThat(report.performedServices()).hasSize(1);
        assertThat(report.attendedCustomers()).containsExactly("Carlos Lopez");
        assertThat(report.attendedVehicles()).containsExactly("DEF-456");
        assertThat(report.commonServices().getFirst().serviceName()).isEqualTo("Cambio de aceite");
        assertThat(report.topCustomers().getFirst().customer()).isEqualTo("Carlos Lopez");
        assertThat(report.topCustomers().getFirst().total()).isEqualTo(3);
        assertThat(report.topVehicles().getFirst().plate()).isEqualTo("DEF-456");
        assertThat(report.topVehicles().getFirst().total()).isEqualTo(2);
    }

    @Test
    void buildRejectsStartDateAfterEndDate() {
        ReportService reportService = new ReportService(
            mock(WorkOrderRepository.class),
            mock(WorkOrderServiceItemRepository.class),
            mock(CustomerRepository.class),
            mock(VehicleRepository.class),
            new WorkOrderResponseMapper()
        );

        assertThatThrownBy(() -> reportService.build(LocalDate.of(2026, 5, 1), LocalDate.of(2026, 4, 1)))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("fecha de inicio");
    }

    private WorkOrder completedWorkOrder() {
        Customer customer = new Customer();
        customer.setFirstName("Carlos");
        customer.setLastName("Lopez");

        Vehicle vehicle = new Vehicle();
        vehicle.setPlate("DEF-456");
        vehicle.setCustomer(customer);

        WorkOrder workOrder = new WorkOrder();
        workOrder.setId(10L);
        workOrder.setOrderNumber("ORD-010");
        workOrder.setCustomer(customer);
        workOrder.setVehicle(vehicle);
        workOrder.setReceptionDate(LocalDateTime.of(2026, 4, 10, 9, 0));
        workOrder.setCompletedAt(LocalDateTime.of(2026, 4, 10, 15, 0));
        workOrder.setStatus(WorkOrderStatus.COMPLETED);
        workOrder.setFinalCost(new BigDecimal("350.00"));
        return workOrder;
    }
}
