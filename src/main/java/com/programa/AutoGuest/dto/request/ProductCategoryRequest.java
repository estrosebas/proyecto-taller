package com.programa.AutoGuest.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ProductCategoryRequest(
    @NotBlank(message = "El nombre de la categoria es obligatorio.")
    @Size(max = 100, message = "El nombre no debe superar 100 caracteres.")
    String name,

    @Size(max = 255, message = "La descripcion no debe superar 255 caracteres.")
    String description
) {
}
