package com.programa.AutoGuest.dto.request;

import com.programa.AutoGuest.entity.enums.InvoiceStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record InvoiceRequest(
    Long workOrderId,

    @NotNull(message = "El cliente de la factura es obligatorio.")
    Long customerId,

    @Size(max = 40, message = "El numero de factura no debe superar 40 caracteres.")
    String invoiceNumber,

    LocalDateTime issueDate,

    LocalDate dueDate,

    InvoiceStatus status,

    @PositiveOrZero(message = "El subtotal no puede ser negativo.")
    BigDecimal subtotal,

    @PositiveOrZero(message = "El descuento no puede ser negativo.")
    BigDecimal discountTotal,

    @PositiveOrZero(message = "El impuesto no puede ser negativo.")
    BigDecimal taxTotal,

    String notes
) {
}
