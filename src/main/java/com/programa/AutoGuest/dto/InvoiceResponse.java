package com.programa.AutoGuest.dto;

import com.programa.AutoGuest.entity.enums.InvoiceStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record InvoiceResponse(
    Long id,
    Long workOrderId,
    String workOrderNumber,
    Long customerId,
    String customer,
    String invoiceNumber,
    LocalDateTime issueDate,
    LocalDate dueDate,
    InvoiceStatus status,
    BigDecimal subtotal,
    BigDecimal discountTotal,
    BigDecimal taxTotal,
    BigDecimal total,
    String notes
) {
}
