package com.programa.AutoGuest.dto;

public record CustomerResponse(
    Long id,
    String firstName,
    String lastName,
    String fullName,
    String documentNumber,
    String phone,
    String email,
    String address,
    Boolean active,
    String notes
) {
}
