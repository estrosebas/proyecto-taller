package com.programa.AutoGuest.dto;

import java.math.BigDecimal;

public record CompanyConfigResponse(
    Long id,
    String businessName,
    String tradeName,
    String ruc,
    String address,
    String phone,
    String email,
    String currency,
    BigDecimal taxRate,
    String logoUrl
) {
}
