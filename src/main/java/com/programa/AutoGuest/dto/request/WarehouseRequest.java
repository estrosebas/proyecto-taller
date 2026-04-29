package com.programa.AutoGuest.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record WarehouseRequest(
    Long branchId,

    @NotBlank(message = "El nombre del almacen es obligatorio.")
    @Size(max = 120, message = "El nombre no debe superar 120 caracteres.")
    String name,

    @Size(max = 255, message = "La descripcion no debe superar 255 caracteres.")
    String description,

    Boolean active
) {
}
