package com.programa.AutoGuest.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;

public record WorkOrderProductRequest(
    @NotNull(message = "La orden de trabajo es obligatoria.")
    Long workOrderId,

    @NotNull(message = "El producto es obligatorio.")
    Long productId,

    Long warehouseId,

    @Positive(message = "La cantidad del producto debe ser mayor que cero.")
    BigDecimal quantity,

    @PositiveOrZero(message = "El precio unitario del producto no puede ser negativo.")
    BigDecimal unitPrice,

    @PositiveOrZero(message = "El descuento del producto no puede ser negativo.")
    BigDecimal discount
) {
}
