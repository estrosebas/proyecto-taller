package com.programa.AutoGuest.dto;

public record VehicleModelResponse(
    Long id,
    Long brandId,
    String brandName,
    String name,
    Integer yearFrom,
    Integer yearTo
) {
}
