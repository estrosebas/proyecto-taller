package com.programa.AutoGuest.dto;

import java.math.BigDecimal;

public record InventoryItemResponse(
    Long id,
    Long productId,
    String product,
    String sku,
    Long warehouseId,
    String warehouse,
    BigDecimal quantity,
    BigDecimal reservedQuantity,
    BigDecimal availableQuantity,
    String location
) {
}
