package com.undercontroll.domain.model;

import com.undercontroll.domain.model.auth.UserType;
import java.time.LocalDateTime;

public final class UserBuilder {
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

    UserBuilder() {
    }

    public UserBuilder id(final Integer id) {
        this.id = id;
        return this;
    }

    public UserBuilder name(final String name) {
        this.name = name;
        return this;
    }

    public UserBuilder lastName(final String lastName) {
        this.lastName = lastName;
        return this;
    }

    public UserBuilder email(final String email) {
        this.email = email;
        return this;
    }

    public UserBuilder password(final String password) {
        this.password = password;
        return this;
    }

    public UserBuilder address(final String address) {
        this.address = address;
        return this;
    }

    public UserBuilder cpf(final String cpf) {
        this.cpf = cpf;
        return this;
    }

    public UserBuilder CEP(final String CEP) {
        this.CEP = CEP;
        return this;
    }

    public UserBuilder phone(final String phone) {
        this.phone = phone;
        return this;
    }

    public UserBuilder alreadyRecurrent(final Boolean alreadyRecurrent) {
        this.alreadyRecurrent = alreadyRecurrent;
        return this;
    }

    public UserBuilder inFirstLogin(final Boolean inFirstLogin) {
        this.inFirstLogin = inFirstLogin;
        return this;
    }

    public UserBuilder avatarUrl(final String avatarUrl) {
        this.avatarUrl = avatarUrl;
        return this;
    }

    public UserBuilder hasWhatsApp(final Boolean hasWhatsApp) {
        this.hasWhatsApp = hasWhatsApp;
        return this;
    }

    public UserBuilder createdAt(final LocalDateTime createdAt) {
        this.createdAt = createdAt;
        return this;
    }

    public UserBuilder userType(final UserType userType) {
        this.userType = userType;
        return this;
    }

    public UserBuilder sessionVersion(long sessionVersion) {
        this.sessionVersion = sessionVersion;
        return this;
    }

    public User build() {
        return new User(this.id, this.name, this.lastName, this.email, this.password, this.address, this.cpf, this.CEP, this.phone, this.alreadyRecurrent, this.inFirstLogin, this.avatarUrl, this.hasWhatsApp, this.createdAt, this.userType, this.sessionVersion);
    }

    @Override
    public java.lang.String toString() {
        return "UserBuilder(id=" + this.id + ", name=" + this.name + ", lastName=" + this.lastName + ", email=" + this.email + ", password=" + this.password + ", address=" + this.address + ", cpf=" + this.cpf + ", CEP=" + this.CEP + ", phone=" + this.phone + ", alreadyRecurrent=" + this.alreadyRecurrent + ", inFirstLogin=" + this.inFirstLogin + ", avatarUrl=" + this.avatarUrl + ", hasWhatsApp=" + this.hasWhatsApp + ", createdAt=" + this.createdAt + ", userType=" + this.userType + ")";
    }
}
