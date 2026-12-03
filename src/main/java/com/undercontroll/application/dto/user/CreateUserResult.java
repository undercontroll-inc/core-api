package com.undercontroll.application.dto.user;

import com.undercontroll.domain.model.auth.UserType;

public record CreateUserResult(
        String name,
        String email,
        String lastName,
        String address,
        String cpf,
        String CEP,
        String phone,
        String avatarUrl,
        UserType userType
) {
}
