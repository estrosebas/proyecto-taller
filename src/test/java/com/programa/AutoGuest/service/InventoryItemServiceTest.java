package com.programa.AutoGuest.service;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.programa.AutoGuest.dto.request.InventoryItemRequest;
import com.programa.AutoGuest.entity.Product;
import com.programa.AutoGuest.entity.Warehouse;
import com.programa.AutoGuest.mapper.InventoryResponseMapper;
import com.programa.AutoGuest.repository.InventoryItemRepository;
import com.programa.AutoGuest.repository.ProductRepository;
import com.programa.AutoGuest.repository.WarehouseRepository;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class InventoryItemServiceTest {

    @Test
    void createRejectsReservedQuantityGreaterThanStock() {
        InventoryItemRepository inventoryRepository = mock(InventoryItemRepository.class);
        ProductRepository productRepository = mock(ProductRepository.class);
        WarehouseRepository warehouseRepository = mock(WarehouseRepository.class);
        InventoryItemService inventoryItemService = new InventoryItemService(
            inventoryRepository,
            productRepository,
            warehouseRepository,
            new InventoryResponseMapper()
        );
        Product product = new Product();
        product.setId(1L);
        product.setActive(true);
        Warehouse warehouse = new Warehouse();
        warehouse.setId(2L);
        warehouse.setActive(true);

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(warehouseRepository.findById(2L)).thenReturn(Optional.of(warehouse));

        assertThatThrownBy(() -> inventoryItemService.create(new InventoryItemRequest(
            1L,
            2L,
            new BigDecimal("5"),
            new BigDecimal("6"),
            "A1"
        )))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("reservada");
    }
}
