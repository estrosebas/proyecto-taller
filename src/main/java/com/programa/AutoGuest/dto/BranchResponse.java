package com.programa.AutoGuest.dto;

public record BranchResponse(
    Long id,
    String name,
    String address,
    String city,
    String phone,
    String email,
    Boolean active
) {
}
