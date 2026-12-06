package com.undercontroll.infrastructure.persistence.entity;

import com.undercontroll.domain.model.auth.UserType;
import java.time.LocalDateTime;
import lombok.Setter;
import lombok.experimental.Accessors;

@Setter
@Accessors(fluent = true, chain = true)
public final class UserJpaEntityBuilder {
    private Integer id;
    private String name;
    private String lastName;
    private String email;
    private String password;
    private String address;
    private String cpf;
    private String CEP;
    private String phone;
    private Boolean alreadyRecurrent;
    private Boolean inFirstLogin;
    private String avatarUrl;
    private Boolean hasWhatsApp;
    private LocalDateTime createdAt;
    private UserType userType;
    private long sessionVersion;

    UserJpaEntityBuilder() {}

    public UserJpaEntity build() {
        return new UserJpaEntity(
                id,
                name,
                lastName,
                email,
                password,
                address,
                cpf,
                CEP,
                phone,
                alreadyRecurrent,
                inFirstLogin,
                avatarUrl,
                hasWhatsApp,
                createdAt,
                userType,
                sessionVersion);
    }
}
