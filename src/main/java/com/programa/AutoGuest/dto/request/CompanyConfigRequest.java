package com.programa.AutoGuest.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record CompanyConfigRequest(
    @NotBlank(message = "La razon social es obligatoria.")
    @Size(max = 150, message = "La razon social no debe superar 150 caracteres.")
    String businessName,

    @Size(max = 150, message = "El nombre comercial no debe superar 150 caracteres.")
    String tradeName,

    @NotBlank(message = "El RUC es obligatorio.")
    @Size(max = 20, message = "El RUC no debe superar 20 caracteres.")
    String ruc,

    @Size(max = 255, message = "La direccion no debe superar 255 caracteres.")
    String address,

    @Size(max = 30, message = "El telefono no debe superar 30 caracteres.")
    String phone,

    @Email(message = "El email de la empresa no tiene un formato valido.")
    @Size(max = 120, message = "El email no debe superar 120 caracteres.")
    String email,

    @Size(max = 10, message = "La moneda no debe superar 10 caracteres.")
    String currency,

    @PositiveOrZero(message = "La tasa de impuesto no puede ser negativa.")
    BigDecimal taxRate,

    @Size(max = 255, message = "La URL del logo no debe superar 255 caracteres.")
    String logoUrl
) {
}
