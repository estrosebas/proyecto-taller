package com.programa.AutoGuest.service;

import com.programa.AutoGuest.mapper.WorkOrderResponseMapper;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.programa.AutoGuest.dto.HistoryItemResponse;
import com.programa.AutoGuest.entity.Customer;
import com.programa.AutoGuest.entity.Vehicle;
import com.programa.AutoGuest.entity.WorkOrder;
import com.programa.AutoGuest.entity.enums.WorkOrderStatus;
import com.programa.AutoGuest.repository.WorkOrderRepository;
import com.programa.AutoGuest.repository.WorkOrderServiceItemRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;

class HistoryServiceTest {

    @Test
    void searchRejectsStatusesThatAreNotCompleted() {
        HistoryService historyService = new HistoryService(
            mock(WorkOrderRepository.class),
            mock(WorkOrderServiceItemRepository.class),
            new WorkOrderResponseMapper()
        );

        assertThatThrownBy(() -> historyService.search(null, null, null, null, null, WorkOrderStatus.PENDING))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("solo permite consultar servicios completados");
    }

    @Test
    void searchUsesCompletedStatusByDefault() {
        WorkOrderRepository workOrderRepository = mock(WorkOrderRepository.class);
        WorkOrderServiceItemRepository itemRepository = mock(WorkOrderServiceItemRepository.class);
        HistoryService historyService = new HistoryService(
            workOrderRepository,
            itemRepository,
            new WorkOrderResponseMapper()
        );
        WorkOrder workOrder = completedWorkOrder();

        when(workOrderRepository.search(
            eq(WorkOrderStatus.COMPLETED),
            isNull(),
            isNull(),
            isNull(),
            isNull(),
            isNull()
        )).thenReturn(List.of(workOrder));
        when(itemRepository.findByWorkOrderIdIn(List.of(10L))).thenReturn(List.of());

        List<HistoryItemResponse> history = historyService.search(null, null, null, null, null, null);

        assertThat(history).hasSize(1);
        assertThat(history.getFirst().status()).isEqualTo("COMPLETED");
        verify(workOrderRepository).search(
            eq(WorkOrderStatus.COMPLETED),
            isNull(),
            isNull(),
            isNull(),
            isNull(),
            isNull()
        );
    }

    private WorkOrder completedWorkOrder() {
        Customer customer = new Customer();
        customer.setFirstName("Maria");
        customer.setLastName("Garcia");

        Vehicle vehicle = new Vehicle();
        vehicle.setPlate("XYZ-789");
        vehicle.setCustomer(customer);

        WorkOrder workOrder = new WorkOrder();
        workOrder.setId(10L);
        workOrder.setOrderNumber("ORD-010");
        workOrder.setCustomer(customer);
        workOrder.setVehicle(vehicle);
        workOrder.setReceptionDate(LocalDateTime.of(2026, 4, 20, 9, 0));
        workOrder.setCompletedAt(LocalDateTime.of(2026, 4, 21, 11, 0));
        workOrder.setStatus(WorkOrderStatus.COMPLETED);
        workOrder.setNotes("Completado");
        return workOrder;
    }
}
