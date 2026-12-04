package com.undercontroll.application.dto.user;

public enum UserType {
    ADMINISTRATOR, CUSTOMER;

    public static UserType fromDomain(com.undercontroll.domain.model.auth.UserType value) {
        return value == null ? null : valueOf(value.name());
    }

    public com.undercontroll.domain.model.auth.UserType toDomain() {
        return com.undercontroll.domain.model.auth.UserType.valueOf(name());
    }
}
