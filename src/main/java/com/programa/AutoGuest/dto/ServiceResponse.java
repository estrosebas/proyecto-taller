package com.programa.AutoGuest.dto;

import java.math.BigDecimal;

public record ServiceResponse(
    Long id,
    Long categoryId,
    String categoryName,
    String name,
    String description,
    BigDecimal basePrice,
    Integer estimatedMinutes,
    Boolean active
) {
}
