package com.undercontroll.application.dto.user;

import com.undercontroll.domain.model.auth.UserType;

public record UpdateUserCommand(
        String name,
        String lastName,
        String password,
        String address,
        String cpf,
        String phone,
        String avatarUrl,
        String CEP,
        Boolean alreadyRecurrent,
        Boolean hasWhatsApp,
        Boolean inFirstLogin,
        UserType userType
) {
}
