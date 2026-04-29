package com.programa.AutoGuest.dto;

import java.math.BigDecimal;

public record InvoiceItemResponse(
    Long id,
    Long invoiceId,
    String invoiceNumber,
    Long productId,
    String product,
    Long serviceId,
    String service,
    String description,
    BigDecimal quantity,
    BigDecimal unitPrice,
    BigDecimal discount,
    BigDecimal taxAmount,
    BigDecimal subtotal
) {
}
