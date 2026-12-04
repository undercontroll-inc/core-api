package com.undercontroll.application.dto.user;



public record CreateUserCommand(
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
