package com.programa.AutoGuest.dto.request;

import com.programa.AutoGuest.entity.enums.WorkOrderStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record WorkOrderCreateRequest(
    Long branchId,

    @NotNull(message = "El vehiculo es obligatorio para crear un mantenimiento.")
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

    String notes,

    @NotEmpty(message = "La orden debe incluir al menos un servicio.")
    @Valid
    List<WorkOrderServiceItemRequest> services
) {
}
