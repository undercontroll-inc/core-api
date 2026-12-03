package com.undercontroll.application.port.in.user;

import com.undercontroll.domain.model.auth.UserType;

public interface CreateUserUseCase {

    Output execute(Input input);

    record Input(
            String name,
            String email,
            String phone,
            String lastName,
            String password,
            String address,
            String cpf,
            String avatarUrl,
            UserType userType,
            Boolean hasWhatsApp,
            Boolean alreadyRecurrent,
            Boolean inFirstLogin,
            String CEP
    ) {
    }

    record Output(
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
}
