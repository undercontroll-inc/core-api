package com.undercontroll.presentation.rest.response.user;

import com.undercontroll.application.dto.user.UserType;

public record CreateUserResponse(
        String name,
        String email,
        String lastName,
        String address,
        String cpf,
        String CEP,
        String phone,
        String avatarUrl,
        UserType userType
) {}
