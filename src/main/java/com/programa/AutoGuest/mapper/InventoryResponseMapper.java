package com.programa.AutoGuest.mapper;

import com.programa.AutoGuest.dto.InventoryItemResponse;
import com.programa.AutoGuest.entity.InventoryItem;
import com.programa.AutoGuest.entity.Product;
import com.programa.AutoGuest.entity.Warehouse;
import org.springframework.stereotype.Component;

@Component
public class InventoryResponseMapper {

    public InventoryItemResponse toInventoryItemResponse(InventoryItem item) {
        if (item == null) {
            return null;
        }

        Product product = item.getProduct();
        Warehouse warehouse = item.getWarehouse();

        return new InventoryItemResponse(
            item.getId(),
            product != null ? product.getId() : null,
            product != null ? product.getName() : null,
            product != null ? product.getSku() : null,
            warehouse != null ? warehouse.getId() : null,
            warehouse != null ? warehouse.getName() : null,
            item.getQuantity(),
            item.getReservedQuantity(),
            item.getQuantity().subtract(item.getReservedQuantity()),
            item.getLocation()
        );
    }
}
