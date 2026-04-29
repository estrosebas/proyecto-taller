package com.programa.AutoGuest.dto;

import com.programa.AutoGuest.entity.enums.PaymentMethod;
import com.programa.AutoGuest.entity.enums.PaymentStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentResponse(
    Long id,
    Long invoiceId,
    String invoiceNumber,
    LocalDateTime paymentDate,
    PaymentMethod method,
    PaymentStatus status,
    BigDecimal amount,
    String referenceNumber,
    String notes
) {
}
