package com.programa.AutoGuest.dto;

import java.math.BigDecimal;

public record WorkOrderProductResponse(
    Long id,
    Long workOrderId,
    String orderNumber,
    Long productId,
    String product,
    String sku,
    Long warehouseId,
    String warehouse,
    BigDecimal quantity,
    BigDecimal unitPrice,
    BigDecimal discount,
    BigDecimal subtotal
) {
}
