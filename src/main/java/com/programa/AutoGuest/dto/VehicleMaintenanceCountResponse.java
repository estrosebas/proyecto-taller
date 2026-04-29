package com.programa.AutoGuest.dto;

public record VehicleMaintenanceCountResponse(
    String plate,
    String vehicle,
    long total
) {
}
