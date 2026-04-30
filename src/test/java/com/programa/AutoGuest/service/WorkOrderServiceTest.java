package com.programa.AutoGuest.service;

import com.programa.AutoGuest.mapper.WorkOrderResponseMapper;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.programa.AutoGuest.dto.WorkOrderDetailResponse;
import com.programa.AutoGuest.dto.request.WorkOrderCreateRequest;
import com.programa.AutoGuest.dto.request.WorkOrderServiceItemRequest;
import com.programa.AutoGuest.entity.Customer;
import com.programa.AutoGuest.entity.ServiceCategory;
import com.programa.AutoGuest.entity.Vehicle;
import com.programa.AutoGuest.entity.VehicleBrand;
import com.programa.AutoGuest.entity.VehicleModel;
import com.programa.AutoGuest.entity.WorkOrder;
import com.programa.AutoGuest.entity.WorkOrderProduct;
import com.programa.AutoGuest.entity.WorkOrderServiceItem;
import com.programa.AutoGuest.entity.enums.WorkOrderStatus;
import com.programa.AutoGuest.repository.BranchRepository;
import com.programa.AutoGuest.repository.ServiceRepository;
import com.programa.AutoGuest.repository.UserRepository;
import com.programa.AutoGuest.repository.VehicleRepository;
import com.programa.AutoGuest.repository.WorkOrderProductRepository;
import com.programa.AutoGuest.repository.WorkOrderRepository;
import com.programa.AutoGuest.repository.WorkOrderServiceItemRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class WorkOrderServiceTest {

    private WorkOrderRepository workOrderRepository;
    private VehicleRepository vehicleRepository;
    private ServiceRepository serviceRepository;
    private WorkOrderServiceItemRepository itemRepository;
    private WorkOrderProductRepository productItemRepository;
    private WorkOrderService workOrderService;

    @BeforeEach
    void setUp() {
        workOrderRepository = mock(WorkOrderRepository.class);
        vehicleRepository = mock(VehicleRepository.class);
        serviceRepository = mock(ServiceRepository.class);
        itemRepository = mock(WorkOrderServiceItemRepository.class);
        productItemRepository = mock(WorkOrderProductRepository.class);
        workOrderService = new WorkOrderService(
            workOrderRepository,
            vehicleRepository,
            mock(BranchRepository.class),
            mock(UserRepository.class),
            serviceRepository,
            itemRepository,
            productItemRepository,
            new WorkOrderResponseMapper()
        );
    }

    @Test
    void createPersistsOrderWithServicesAndTotals() {
        Vehicle vehicle = vehicle();
        com.programa.AutoGuest.entity.Service service = service("Cambio de aceite", "120.00");
        WorkOrderCreateRequest request = new WorkOrderCreateRequest(
            null,
            vehicle.getId(),
            null,
            null,
            null,
            WorkOrderStatus.PENDING,
            15000,
            "Cambio preventivo",
            null,
            null,
            "Sin observaciones",
            List.of(new WorkOrderServiceItemRequest(service.getId(), null, new BigDecimal("2"), null, BigDecimal.ZERO, null))
        );

        when(vehicleRepository.findById(vehicle.getId())).thenReturn(Optional.of(vehicle));
        when(serviceRepository.findById(service.getId())).thenReturn(Optional.of(service));
        when(workOrderRepository.existsByOrderNumber(any())).thenReturn(false);
        when(workOrderRepository.save(any(WorkOrder.class))).thenAnswer(invocation -> {
            WorkOrder workOrder = invocation.getArgument(0);
            if (workOrder.getId() == null) {
                workOrder.setId(10L);
            }
            return workOrder;
        });
        when(itemRepository.saveAll(any())).thenAnswer(invocation -> invocation.getArgument(0));

        WorkOrderDetailResponse response = workOrderService.create(request);

        assertThat(response.id()).isEqualTo(10L);
        assertThat(response.customer()).isEqualTo("Juan Perez");
        assertThat(response.services()).containsExactly("Cambio de aceite");
        assertThat(response.estimatedCost()).isEqualByComparingTo("240.00");
        verify(itemRepository).saveAll(any());
    }

    @Test
    void createRejectsOrderWithoutServices() {
        Vehicle vehicle = vehicle();
        WorkOrderCreateRequest request = new WorkOrderCreateRequest(
            null,
            vehicle.getId(),
            null,
            null,
            null,
            null,
            null,
            null,
            null,
            null,
            null,
            List.of()
        );
        when(vehicleRepository.findById(vehicle.getId())).thenReturn(Optional.of(vehicle));
        when(workOrderRepository.existsByOrderNumber(any())).thenReturn(false);
        when(workOrderRepository.save(any(WorkOrder.class))).thenAnswer(invocation -> invocation.getArgument(0));

        assertThatThrownBy(() -> workOrderService.create(request))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("al menos un servicio");
    }

    @Test
    void startAndCompleteMovesOrderToCompletedHistoryState() {
        WorkOrder workOrder = new WorkOrder();
        workOrder.setId(10L);
        workOrder.setVehicle(vehicle());
        workOrder.setCustomer(vehicle().getCustomer());
        workOrder.setOrderNumber("ORD-001");
        workOrder.setStatus(WorkOrderStatus.PENDING);
        workOrder.setGrandTotal(new BigDecimal("240.00"));

        when(workOrderRepository.findById(10L)).thenReturn(Optional.of(workOrder));
        when(workOrderRepository.save(any(WorkOrder.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(itemRepository.existsByWorkOrderId(10L)).thenReturn(true);

        WorkOrder started = workOrderService.start(10L);
        assertThat(started.getStatus()).isEqualTo(WorkOrderStatus.IN_PROGRESS);

        WorkOrder completed = workOrderService.complete(10L, null, "Trabajo terminado");

        assertThat(completed.getStatus()).isEqualTo(WorkOrderStatus.COMPLETED);
        assertThat(completed.getCompletedAt()).isNotNull();
        assertThat(completed.getFinalCost()).isEqualByComparingTo("240.00");
        assertThat(completed.getNotes()).isEqualTo("Trabajo terminado");
    }

    @Test
    void completeRejectsAlreadyCompletedOrderWithoutChangingHistoryData() {
        LocalDateTime originalCompletedAt = LocalDateTime.of(2026, 4, 1, 15, 30);
        WorkOrder workOrder = new WorkOrder();
        workOrder.setId(10L);
        workOrder.setStatus(WorkOrderStatus.COMPLETED);
        workOrder.setCompletedAt(originalCompletedAt);
        workOrder.setFinalCost(new BigDecimal("240.00"));
        workOrder.setNotes("Trabajo terminado");

        when(workOrderRepository.findById(10L)).thenReturn(Optional.of(workOrder));

        assertThatThrownBy(() -> workOrderService.complete(10L, new BigDecimal("999.00"), "Cambio indebido"))
            .isInstanceOf(IllegalStateException.class)
            .hasMessageContaining("ya esta completada");

        assertThat(workOrder.getCompletedAt()).isEqualTo(originalCompletedAt);
        assertThat(workOrder.getFinalCost()).isEqualByComparingTo("240.00");
        assertThat(workOrder.getNotes()).isEqualTo("Trabajo terminado");
        verify(workOrderRepository, never()).save(any(WorkOrder.class));
    }

    @Test
    void recalculateTotalsIncludesServicesAndProducts() {
        WorkOrder workOrder = new WorkOrder();
        workOrder.setId(10L);
        workOrder.setStatus(WorkOrderStatus.PENDING);
        workOrder.setDiscountTotal(new BigDecimal("5.00"));
        workOrder.setTaxTotal(new BigDecimal("9.00"));

        WorkOrderServiceItem serviceItem = new WorkOrderServiceItem();
        serviceItem.setSubtotal(new BigDecimal("100.00"));

        WorkOrderProduct productItem = new WorkOrderProduct();
        productItem.setSubtotal(new BigDecimal("40.00"));

        when(workOrderRepository.findById(10L)).thenReturn(Optional.of(workOrder));
        when(itemRepository.findByWorkOrderIdOrderById(10L)).thenReturn(List.of(serviceItem));
        when(productItemRepository.findByWorkOrderIdOrderById(10L)).thenReturn(List.of(productItem));
        when(workOrderRepository.save(any(WorkOrder.class))).thenAnswer(invocation -> invocation.getArgument(0));

        WorkOrder recalculated = workOrderService.recalculateTotals(10L);

        assertThat(recalculated.getLaborTotal()).isEqualByComparingTo("100.00");
        assertThat(recalculated.getProductsTotal()).isEqualByComparingTo("40.00");
        assertThat(recalculated.getGrandTotal()).isEqualByComparingTo("144.00");
        assertThat(recalculated.getEstimatedCost()).isEqualByComparingTo("144.00");
    }

    @Test
    void deleteRejectsOrderWithProducts() {
        when(itemRepository.existsByWorkOrderId(10L)).thenReturn(false);
        when(productItemRepository.existsByWorkOrderId(10L)).thenReturn(true);

        assertThatThrownBy(() -> workOrderService.deleteById(10L))
            .isInstanceOf(IllegalStateException.class)
            .hasMessageContaining("productos");

        verify(workOrderRepository, never()).deleteById(10L);
    }

    private Vehicle vehicle() {
        Customer customer = new Customer();
        customer.setId(1L);
        customer.setFirstName("Juan");
        customer.setLastName("Perez");

        VehicleBrand brand = new VehicleBrand();
        brand.setId(2L);
        brand.setName("Toyota");

        VehicleModel model = new VehicleModel();
        model.setId(3L);
        model.setBrand(brand);
        model.setName("Corolla");

        Vehicle vehicle = new Vehicle();
        vehicle.setId(4L);
        vehicle.setCustomer(customer);
        vehicle.setModel(model);
        vehicle.setPlate("ABC-123");
        return vehicle;
    }

    private com.programa.AutoGuest.entity.Service service(String name, String price) {
        ServiceCategory category = new ServiceCategory();
        category.setId(5L);

        com.programa.AutoGuest.entity.Service service = new com.programa.AutoGuest.entity.Service();
        service.setId(6L);
        service.setCategory(category);
        service.setName(name);
        service.setBasePrice(new BigDecimal(price));
        return service;
    }
}
