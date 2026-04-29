package com.programa.AutoGuest.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record InventoryItemRequest(
    @NotNull(message = "El producto del inventario es obligatorio.")
    Long productId,

    @NotNull(message = "El almacen del inventario es obligatorio.")
    Long warehouseId,

    @NotNull(message = "La cantidad disponible es obligatoria.")
    @PositiveOrZero(message = "La cantidad no puede ser negativa.")
    BigDecimal quantity,

    @PositiveOrZero(message = "La cantidad reservada no puede ser negativa.")
    BigDecimal reservedQuantity,

    @Size(max = 80, message = "La ubicacion no debe superar 80 caracteres.")
    String location
) {
}
