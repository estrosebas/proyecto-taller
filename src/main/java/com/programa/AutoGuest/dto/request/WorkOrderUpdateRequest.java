package com.programa.AutoGuest.dto.request;

import com.programa.AutoGuest.entity.enums.WorkOrderStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record WorkOrderUpdateRequest(
    Long branchId,

    @NotNull(message = "El vehiculo es obligatorio para actualizar un mantenimiento.")
    Long vehicleId,

    Long assignedUserId,

    LocalDateTime receptionDate,

    LocalDateTime promisedDate,

    WorkOrderStatus status,

    @PositiveOrZero(message = "El odometro no puede ser negativo.")
    Integer odometer,

    String customerComplaint,

    String diagnosis,

    @PositiveOrZero(message = "El costo estimado no puede ser negativo.")
    BigDecimal estimatedCost,

    @PositiveOrZero(message = "El costo final no puede ser negativo.")
    BigDecimal finalCost,

    String notes
) {
}
