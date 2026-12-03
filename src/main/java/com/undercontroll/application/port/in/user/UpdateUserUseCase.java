package com.undercontroll.application.port.in.user;

import com.undercontroll.domain.model.auth.UserType;

public interface UpdateUserUseCase {

    void execute(Integer userId, Input input);

    record Input(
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
}
