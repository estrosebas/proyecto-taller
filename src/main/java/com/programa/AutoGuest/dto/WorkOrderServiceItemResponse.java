package com.programa.AutoGuest.dto;

import java.math.BigDecimal;

public record WorkOrderServiceItemResponse(
    Long id,
    Long workOrderId,
    String orderNumber,
    Long serviceId,
    String service,
    Long technicianId,
    String technician,
    BigDecimal quantity,
    BigDecimal unitPrice,
    BigDecimal discount,
    BigDecimal subtotal,
    String notes
) {
}
