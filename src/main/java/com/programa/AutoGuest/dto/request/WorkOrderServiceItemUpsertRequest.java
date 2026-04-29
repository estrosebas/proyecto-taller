package com.programa.AutoGuest.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;

public record WorkOrderServiceItemUpsertRequest(
    @NotNull(message = "La orden de trabajo es obligatoria.")
    Long workOrderId,

    @NotNull(message = "El tipo de servicio es obligatorio.")
    Long serviceId,

    Long technicianId,

    @Positive(message = "La cantidad del servicio debe ser mayor que cero.")
    BigDecimal quantity,

    @PositiveOrZero(message = "El precio unitario del servicio no puede ser negativo.")
    BigDecimal unitPrice,

    @PositiveOrZero(message = "El descuento del servicio no puede ser negativo.")
    BigDecimal discount,

    String notes
) {
}
