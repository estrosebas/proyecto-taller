package com.programa.AutoGuest.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record VehicleModelRequest(
    @NotNull(message = "La marca del modelo es obligatoria.")
    Long brandId,

    @NotBlank(message = "El nombre del modelo es obligatorio.")
    @Size(max = 100, message = "El nombre no debe superar 100 caracteres.")
    String name,

    @Min(value = 1900, message = "El anio inicial no puede ser menor a 1900.")
    @Max(value = 2100, message = "El anio inicial no tiene un valor valido.")
    Integer yearFrom,

    @Min(value = 1900, message = "El anio final no puede ser menor a 1900.")
    @Max(value = 2100, message = "El anio final no tiene un valor valido.")
    Integer yearTo
) {
}
