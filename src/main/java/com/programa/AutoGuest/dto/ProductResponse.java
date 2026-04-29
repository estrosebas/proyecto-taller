package com.programa.AutoGuest.dto;

import java.math.BigDecimal;

public record ProductResponse(
    Long id,
    Long categoryId,
    String categoryName,
    Long supplierId,
    String supplierName,
    String sku,
    String name,
    String description,
    BigDecimal unitPrice,
    BigDecimal costPrice,
    Integer minimumStock,
    Boolean active
) {
}
