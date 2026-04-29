package com.programa.AutoGuest.dto.request;

import com.programa.AutoGuest.entity.enums.FuelType;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record VehicleRequest(
    @NotNull(message = "El cliente propietario es obligatorio.")
    Long customerId,

    @NotNull(message = "El modelo del vehiculo es obligatorio.")
    Long modelId,

    @NotBlank(message = "La placa del vehiculo es obligatoria.")
    @Size(max = 15, message = "La placa no debe superar 15 caracteres.")
    String plate,

    @Size(max = 30, message = "El VIN no debe superar 30 caracteres.")
    String vin,

    @Size(max = 40, message = "El color no debe superar 40 caracteres.")
    String color,

    @NotNull(message = "El anio del vehiculo es obligatorio.")
    @Min(value = 1900, message = "El anio del vehiculo no puede ser menor a 1900.")
    @Max(value = 2100, message = "El anio del vehiculo no tiene un valor valido.")
    Integer manufactureYear,

    @NotNull(message = "El kilometraje actual es obligatorio.")
    @PositiveOrZero(message = "El kilometraje no puede ser negativo.")
    Integer mileage,

    @NotNull(message = "El tipo de combustible es obligatorio.")
    FuelType fuelType,

    @Size(max = 50, message = "El numero de motor no debe superar 50 caracteres.")
    String engineNumber,

    String notes
) {
}
