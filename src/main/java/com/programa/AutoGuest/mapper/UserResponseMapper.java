package com.programa.AutoGuest.mapper;

import com.programa.AutoGuest.dto.RoleResponse;
import com.programa.AutoGuest.dto.UserResponse;
import com.programa.AutoGuest.entity.Branch;
import com.programa.AutoGuest.entity.Role;
import com.programa.AutoGuest.entity.User;
import org.springframework.stereotype.Component;

@Component
public class UserResponseMapper {

    public UserResponse toUserResponse(User user) {
        if (user == null) {
            return null;
        }

        Role role = user.getRole();
        Branch branch = user.getBranch();

        return new UserResponse(
            user.getId(),
            role != null ? role.getId() : null,
            role != null ? role.getName() : null,
            branch != null ? branch.getId() : null,
            branch != null ? branch.getName() : null,
            user.getFirstName(),
            user.getLastName(),
            ResponseFormatters.formatUser(user),
            user.getDocumentNumber(),
            user.getPhone(),
            user.getEmail(),
            user.getStatus(),
            user.getHireDate()
        );
    }

    public RoleResponse toRoleResponse(Role role) {
        if (role == null) {
            return null;
        }

        return new RoleResponse(
            role.getId(),
            role.getName(),
            role.getDescription()
        );
    }
}
