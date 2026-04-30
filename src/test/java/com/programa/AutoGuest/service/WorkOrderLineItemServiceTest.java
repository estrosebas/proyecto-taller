package com.programa.AutoGuest.service;

import com.programa.AutoGuest.mapper.WorkOrderItemResponseMapper;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.programa.AutoGuest.dto.WorkOrderProductResponse;
import com.programa.AutoGuest.dto.WorkOrderServiceItemResponse;
import com.programa.AutoGuest.dto.request.WorkOrderProductRequest;
import com.programa.AutoGuest.dto.request.WorkOrderServiceItemUpsertRequest;
import com.programa.AutoGuest.entity.Product;
import com.programa.AutoGuest.entity.ProductCategory;
import com.programa.AutoGuest.entity.ServiceCategory;
import com.programa.AutoGuest.entity.WorkOrder;
import com.programa.AutoGuest.entity.WorkOrderProduct;
import com.programa.AutoGuest.entity.WorkOrderServiceItem;
import com.programa.AutoGuest.entity.enums.WorkOrderStatus;
import com.programa.AutoGuest.repository.ProductRepository;
import com.programa.AutoGuest.repository.ServiceRepository;
import com.programa.AutoGuest.repository.UserRepository;
import com.programa.AutoGuest.repository.WarehouseRepository;
import com.programa.AutoGuest.repository.WorkOrderProductRepository;
import com.programa.AutoGuest.repository.WorkOrderRepository;
import com.programa.AutoGuest.repository.WorkOrderServiceItemRepository;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class WorkOrderLineItemServiceTest {

    @Test
    void serviceItemCreateCalculatesSubtotalAndRecalculatesOrder() {
        WorkOrderServiceItemRepository itemRepository = mock(WorkOrderServiceItemRepository.class);
        WorkOrderRepository workOrderRepository = mock(WorkOrderRepository.class);
        ServiceRepository serviceRepository = mock(ServiceRepository.class);
        WorkOrderService workOrderService = mock(WorkOrderService.class);
        WorkOrderServiceItemService service = new WorkOrderServiceItemService(
            itemRepository,
            workOrderRepository,
            serviceRepository,
            mock(UserRepository.class),
            workOrderService,
            new WorkOrderItemResponseMapper()
        );
        WorkOrder workOrder = workOrder();
        com.programa.AutoGuest.entity.Service serviceCatalog = serviceCatalog();

        when(workOrderRepository.findById(10L)).thenReturn(Optional.of(workOrder));
        when(serviceRepository.findById(20L)).thenReturn(Optional.of(serviceCatalog));
        when(itemRepository.save(any(WorkOrderServiceItem.class))).thenAnswer(invocation -> {
            WorkOrderServiceItem item = invocation.getArgument(0);
            item.setId(30L);
            return item;
        });
        when(itemRepository.findDetailedById(30L)).thenReturn(Optional.empty());

        WorkOrderServiceItemResponse response = service.create(new WorkOrderServiceItemUpsertRequest(
            10L,
            20L,
            null,
            new BigDecimal("2"),
            null,
            new BigDecimal("10.00"),
            "Filtro incluido"
        ));

        assertThat(response.subtotal()).isEqualByComparingTo("190.00");
        assertThat(response.service()).isEqualTo("Cambio de aceite");
        verify(workOrderService).recalculateTotals(10L);
    }

    @Test
    void productItemCreateCalculatesSubtotalAndRecalculatesOrder() {
        WorkOrderProductRepository itemRepository = mock(WorkOrderProductRepository.class);
        WorkOrderRepository workOrderRepository = mock(WorkOrderRepository.class);
        ProductRepository productRepository = mock(ProductRepository.class);
        WorkOrderService workOrderService = mock(WorkOrderService.class);
        WorkOrderProductService service = new WorkOrderProductService(
            itemRepository,
            workOrderRepository,
            productRepository,
            mock(WarehouseRepository.class),
            workOrderService,
            new WorkOrderItemResponseMapper()
        );
        WorkOrder workOrder = workOrder();
        Product product = product();

        when(workOrderRepository.findById(10L)).thenReturn(Optional.of(workOrder));
        when(productRepository.findById(40L)).thenReturn(Optional.of(product));
        when(itemRepository.save(any(WorkOrderProduct.class))).thenAnswer(invocation -> {
            WorkOrderProduct item = invocation.getArgument(0);
            item.setId(50L);
            return item;
        });
        when(itemRepository.findDetailedById(50L)).thenReturn(Optional.empty());

        WorkOrderProductResponse response = service.create(new WorkOrderProductRequest(
            10L,
            40L,
            null,
            new BigDecimal("3"),
            null,
            new BigDecimal("15.00")
        ));

        assertThat(response.subtotal()).isEqualByComparingTo("135.00");
        assertThat(response.product()).isEqualTo("Filtro de aceite");
        verify(workOrderService).recalculateTotals(10L);
    }

    private WorkOrder workOrder() {
        WorkOrder workOrder = new WorkOrder();
        workOrder.setId(10L);
        workOrder.setOrderNumber("ORD-010");
        workOrder.setStatus(WorkOrderStatus.PENDING);
        return workOrder;
    }

    private com.programa.AutoGuest.entity.Service serviceCatalog() {
        ServiceCategory category = new ServiceCategory();
        category.setId(1L);

        com.programa.AutoGuest.entity.Service service = new com.programa.AutoGuest.entity.Service();
        service.setId(20L);
        service.setCategory(category);
        service.setName("Cambio de aceite");
        service.setBasePrice(new BigDecimal("100.00"));
        return service;
    }

    private Product product() {
        ProductCategory category = new ProductCategory();
        category.setId(2L);

        Product product = new Product();
        product.setId(40L);
        product.setCategory(category);
        product.setSku("FIL-001");
        product.setName("Filtro de aceite");
        product.setUnitPrice(new BigDecimal("50.00"));
        return product;
    }
}
