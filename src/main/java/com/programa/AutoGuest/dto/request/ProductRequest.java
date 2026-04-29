package com.programa.AutoGuest.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record ProductRequest(
    @NotNull(message = "La categoria del producto es obligatoria.")
    Long categoryId,

    Long supplierId,

    @NotBlank(message = "El SKU del producto es obligatorio.")
    @Size(max = 60, message = "El SKU no debe superar 60 caracteres.")
    String sku,

    @NotBlank(message = "El nombre del producto es obligatorio.")
    @Size(max = 150, message = "El nombre no debe superar 150 caracteres.")
    String name,

    String description,

    @NotNull(message = "El precio unitario del producto es obligatorio.")
    @PositiveOrZero(message = "El precio unitario no puede ser negativo.")
    BigDecimal unitPrice,

    @PositiveOrZero(message = "El costo no puede ser negativo.")
    BigDecimal costPrice,

    @PositiveOrZero(message = "El stock minimo no puede ser negativo.")
    Integer minimumStock,

    Boolean active
) {
}
