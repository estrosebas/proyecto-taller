package com.programa.AutoGuest.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record ServiceRequest(
    @NotNull(message = "La categoria del servicio es obligatoria.")
    Long categoryId,

    @NotBlank(message = "El nombre del servicio es obligatorio.")
    @Size(max = 150, message = "El nombre no debe superar 150 caracteres.")
    String name,

    String description,

    @NotNull(message = "El precio base del servicio es obligatorio.")
    @PositiveOrZero(message = "El precio base no puede ser negativo.")
    BigDecimal basePrice,

    @Positive(message = "Los minutos estimados deben ser mayores que cero.")
    Integer estimatedMinutes,

    Boolean active
) {
}
