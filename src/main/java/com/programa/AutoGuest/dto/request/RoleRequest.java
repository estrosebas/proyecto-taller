package com.programa.AutoGuest.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RoleRequest(
    @NotBlank(message = "El nombre del rol es obligatorio.")
    @Size(max = 60, message = "El nombre no debe superar 60 caracteres.")
    String name,

    @Size(max = 255, message = "La descripcion no debe superar 255 caracteres.")
    String description
) {
}
