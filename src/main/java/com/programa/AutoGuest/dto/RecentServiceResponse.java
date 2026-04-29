package com.programa.AutoGuest.dto;

import java.time.LocalDateTime;

public record RecentServiceResponse(
    String orderNumber,
    String vehicle,
    String plate,
    String customer,
    LocalDateTime date,
    String status
) {
}
