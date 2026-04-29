package com.programa.AutoGuest.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record InvoiceItemRequest(
    @NotNull(message = "La factura del item es obligatoria.")
    Long invoiceId,

    Long productId,

    Long serviceId,

    @NotBlank(message = "La descripcion del item es obligatoria.")
    @Size(max = 255, message = "La descripcion no debe superar 255 caracteres.")
    String description,

    @NotNull(message = "La cantidad del item es obligatoria.")
    @Positive(message = "La cantidad del item debe ser mayor que cero.")
    BigDecimal quantity,

    @NotNull(message = "El precio unitario del item es obligatorio.")
    @PositiveOrZero(message = "El precio unitario no puede ser negativo.")
    BigDecimal unitPrice,

    @PositiveOrZero(message = "El descuento no puede ser negativo.")
    BigDecimal discount,

    @PositiveOrZero(message = "El impuesto no puede ser negativo.")
    BigDecimal taxAmount
) {
}
