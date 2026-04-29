package com.programa.AutoGuest.dto;

import com.programa.AutoGuest.entity.enums.AppointmentStatus;
import java.time.LocalDate;
import java.time.LocalTime;

public record AppointmentResponse(
    Long id,
    Long branchId,
    String branchName,
    Long customerId,
    String customerName,
    Long vehicleId,
    String vehiclePlate,
    String vehicleName,
    Long serviceId,
    String serviceName,
    Long assignedUserId,
    String assignedUserName,
    LocalDate scheduledDate,
    LocalTime startTime,
    LocalTime endTime,
    AppointmentStatus status,
    String reason,
    String notes
) {
}
