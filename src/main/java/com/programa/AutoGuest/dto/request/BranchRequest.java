package com.programa.AutoGuest.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record BranchRequest(
    @NotBlank(message = "El nombre de la sucursal es obligatorio.")
    @Size(max = 120, message = "El nombre no debe superar 120 caracteres.")
    String name,

    @Size(max = 255, message = "La direccion no debe superar 255 caracteres.")
    String address,

    @Size(max = 80, message = "La ciudad no debe superar 80 caracteres.")
    String city,

    @Size(max = 30, message = "El telefono no debe superar 30 caracteres.")
    String phone,

    @Email(message = "El email de la sucursal no tiene un formato valido.")
    @Size(max = 120, message = "El email no debe superar 120 caracteres.")
    String email,

    Boolean active
) {
}
