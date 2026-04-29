package com.programa.AutoGuest.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SupplierRequest(
    @NotBlank(message = "La razon social del proveedor es obligatoria.")
    @Size(max = 150, message = "La razon social no debe superar 150 caracteres.")
    String businessName,

    @Size(max = 20, message = "El RUC no debe superar 20 caracteres.")
    String ruc,

    @Size(max = 120, message = "El contacto no debe superar 120 caracteres.")
    String contactName,

    @Size(max = 30, message = "El telefono no debe superar 30 caracteres.")
    String phone,

    @Email(message = "El email del proveedor no tiene un formato valido.")
    @Size(max = 120, message = "El email no debe superar 120 caracteres.")
    String email,

    @Size(max = 255, message = "La direccion no debe superar 255 caracteres.")
    String address
) {
}
