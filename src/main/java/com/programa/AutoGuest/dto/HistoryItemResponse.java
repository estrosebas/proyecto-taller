package com.programa.AutoGuest.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record HistoryItemResponse(
    LocalDateTime date,
    String orderNumber,
    String plate,
    String vehicle,
    String customer,
    String serviceDescription,
    String status,
    BigDecimal finalCost,
    String observations
) {
}
