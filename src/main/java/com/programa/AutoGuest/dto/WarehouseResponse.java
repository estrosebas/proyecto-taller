package com.programa.AutoGuest.dto;

public record WarehouseResponse(
    Long id,
    Long branchId,
    String branch,
    String name,
    String description,
    Boolean active
) {
}
