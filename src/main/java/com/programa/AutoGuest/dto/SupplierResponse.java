package com.programa.AutoGuest.dto;

public record SupplierResponse(
    Long id,
    String businessName,
    String ruc,
    String contactName,
    String phone,
    String email,
    String address
) {
}
