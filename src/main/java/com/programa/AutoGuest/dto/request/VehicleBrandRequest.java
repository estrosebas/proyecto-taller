package com.programa.AutoGuest.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record VehicleBrandRequest(
    @NotBlank(message = "El nombre de la marca es obligatorio.")
    @Size(max = 80, message = "El nombre no debe superar 80 caracteres.")
    String name
) {
}
