package com.programa.AutoGuest.dto.request;

import com.programa.AutoGuest.entity.enums.UserStatus;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record UserCreateRequest(
    @NotNull(message = "El rol del usuario es obligatorio.")
    Long roleId,

    Long branchId,

    @NotBlank(message = "El nombre del usuario es obligatorio.")
    @Size(max = 80, message = "El nombre no debe superar 80 caracteres.")
    String firstName,

    @NotBlank(message = "El apellido del usuario es obligatorio.")
    @Size(max = 100, message = "El apellido no debe superar 100 caracteres.")
    String lastName,

    @Size(max = 20, message = "El documento no debe superar 20 caracteres.")
    String documentNumber,

    @Size(max = 30, message = "El telefono no debe superar 30 caracteres.")
    String phone,

    @NotBlank(message = "El email del usuario es obligatorio.")
    @Email(message = "El email del usuario no tiene un formato valido.")
    @Size(max = 120, message = "El email no debe superar 120 caracteres.")
    String email,

    @NotBlank(message = "La contrasena del usuario es obligatoria.")
    @Size(min = 8, max = 72, message = "La contrasena debe tener entre 8 y 72 caracteres.")
    String password,

    UserStatus status,

    LocalDate hireDate
) {
}
