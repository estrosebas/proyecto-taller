package com.programa.AutoGuest.dto.request;

import com.programa.AutoGuest.entity.enums.PaymentMethod;
import com.programa.AutoGuest.entity.enums.PaymentStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentRequest(
    @NotNull(message = "La factura del pago es obligatoria.")
    Long invoiceId,

    LocalDateTime paymentDate,

    @NotNull(message = "El metodo de pago es obligatorio.")
    PaymentMethod method,

    PaymentStatus status,

    @NotNull(message = "El monto del pago es obligatorio.")
    @Positive(message = "El monto del pago debe ser mayor que cero.")
    BigDecimal amount,

    @Size(max = 80, message = "La referencia no debe superar 80 caracteres.")
    String referenceNumber,

    String notes
) {
}
