package com.programa.AutoGuest.dto;

import com.programa.AutoGuest.entity.enums.FuelType;

public record VehicleResponse(
    Long id,
    String plate,
    Long customerId,
    String customer,
    Long modelId,
    String model,
    Long brandId,
    String brand,
    Integer manufactureYear,
    String color,
    Integer mileage,
    FuelType fuelType,
    String vin,
    String engineNumber,
    String notes
) {
}
