package com.programa.AutoGuest.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record CustomerRequest(
    @NotBlank(message = "El nombre del cliente es obligatorio.")
    @Size(max = 80, message = "El nombre no debe superar 80 caracteres.")
    String firstName,

    @NotBlank(message = "El apellido del cliente es obligatorio.")
    @Size(max = 100, message = "El apellido no debe superar 100 caracteres.")
    String lastName,

    @Size(max = 20, message = "El documento no debe superar 20 caracteres.")
    String documentNumber,

    @NotBlank(message = "El telefono del cliente es obligatorio.")
    @Size(max = 30, message = "El telefono no debe superar 30 caracteres.")
    String phone,

    @NotBlank(message = "El email del cliente es obligatorio.")
    @Email(message = "El email del cliente no tiene un formato valido.")
    @Size(max = 120, message = "El email no debe superar 120 caracteres.")
    String email,

    @Size(max = 255, message = "La direccion no debe superar 255 caracteres.")
    String address,

    @PastOrPresent(message = "La fecha de nacimiento no puede estar en el futuro.")
    LocalDate birthDate,

    Boolean active,

    String notes
) {
}
