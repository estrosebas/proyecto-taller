package com.programa.AutoGuest.dto;

import com.programa.AutoGuest.entity.enums.UserStatus;
import java.time.LocalDate;

public record UserResponse(
    Long id,
    Long roleId,
    String role,
    Long branchId,
    String branch,
    String firstName,
    String lastName,
    String fullName,
    String documentNumber,
    String phone,
    String email,
    UserStatus status,
    LocalDate hireDate
) {
}
