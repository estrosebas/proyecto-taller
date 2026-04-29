package com.programa.AutoGuest.dto.request;

import com.programa.AutoGuest.entity.enums.AppointmentStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.time.LocalTime;

public record AppointmentRequest(
    Long branchId,

    @NotNull(message = "El cliente de la cita es obligatorio.")
    Long customerId,

    @NotNull(message = "El vehiculo de la cita es obligatorio.")
    Long vehicleId,

    Long serviceId,

    Long assignedUserId,

    @NotNull(message = "La fecha programada es obligatoria.")
    LocalDate scheduledDate,

    @NotNull(message = "La hora de inicio es obligatoria.")
    LocalTime startTime,

    LocalTime endTime,

    AppointmentStatus status,

    @Size(max = 255, message = "El motivo no debe superar 255 caracteres.")
    String reason,

    String notes
) {
}
