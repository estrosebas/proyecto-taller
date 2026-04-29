package com.programa.AutoGuest.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record WorkOrderDetailResponse(
    Long id,
    String orderNumber,
    String vehicle,
    String plate,
    String customer,
    LocalDateTime receptionDate,
    LocalDateTime promisedDate,
    LocalDateTime completedAt,
    String status,
    List<String> services,
    BigDecimal estimatedCost,
    BigDecimal finalCost,
    String observations
) {
}
