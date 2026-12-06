package com.undercontroll.domain.model;

import com.undercontroll.domain.model.auth.UserType;
import java.time.LocalDateTime;
import java.util.Objects;
import com.undercontroll.domain.exception.InvalidUserException;

public class User {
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

    public void validateRegistration() {
        if (name == null || name.trim().isEmpty()) {
            throw new InvalidUserException("User name cannot be empty");
        }
        if (CEP == null || CEP.isEmpty()) {
            throw new InvalidUserException("CEP cannot be empty");
        }
        if (phone == null || phone.isEmpty()) {
            throw new InvalidUserException("Phone number cannot be empty");
        }
        if (address == null || address.trim().isEmpty()) {
            throw new InvalidUserException("User address cannot be empty");
        }
        if (lastName == null || lastName.trim().isEmpty()) {
            throw new InvalidUserException("User last name cannot be empty");
        }
        if (password == null || password.trim().isEmpty()) {
            throw new InvalidUserException("User password cannot be empty");
        }
    }

    public String fullName() {
        String joined = String.join(" ", Objects.toString(name, ""), Objects.toString(lastName, "")).trim();
        return joined.isBlank() ? null : joined;
    }

    public static UserBuilder builder() {
        return new UserBuilder();
    }

    @Override
    public java.lang.String toString() {
        return "User(id=" + this.getId() + ", name=" + this.getName() + ", lastName=" + this.getLastName() + ", email=" + this.getEmail() + ", password=" + this.getPassword() + ", address=" + this.getAddress() + ", cpf=" + this.getCpf() + ", CEP=" + this.getCEP() + ", phone=" + this.getPhone() + ", alreadyRecurrent=" + this.getAlreadyRecurrent() + ", inFirstLogin=" + this.getInFirstLogin() + ", avatarUrl=" + this.getAvatarUrl() + ", hasWhatsApp=" + this.getHasWhatsApp() + ", createdAt=" + this.getCreatedAt() + ", userType=" + this.getUserType() + ")";
    }

    public long getSessionVersion() {
        return sessionVersion;
    }

    public void invalidateSessions() {
        sessionVersion++;
    }

    public Integer getId() {
        return this.id;
    }

    public String getName() {
        return this.name;
    }

    public String getLastName() {
        return this.lastName;
    }

    public String getEmail() {
        return this.email;
    }

    public String getPassword() {
        return this.password;
    }

    public String getAddress() {
        return this.address;
    }

    public String getCpf() {
        return this.cpf;
    }

    public String getCEP() {
        return this.CEP;
    }

    public String getPhone() {
        return this.phone;
    }

    public Boolean getAlreadyRecurrent() {
        return this.alreadyRecurrent;
    }

    public Boolean getInFirstLogin() {
        return this.inFirstLogin;
    }

    public String getAvatarUrl() {
        return this.avatarUrl;
    }

    public Boolean getHasWhatsApp() {
        return this.hasWhatsApp;
    }

    public LocalDateTime getCreatedAt() {
        return this.createdAt;
    }

    public UserType getUserType() {
        return this.userType;
    }

    public void setId(final Integer id) {
        this.id = id;
    }

    public void setName(final String name) {
        this.name = name;
    }

    public void setLastName(final String lastName) {
        this.lastName = lastName;
    }

    public void setEmail(final String email) {
        this.email = email;
    }

    public void setPassword(final String password) {
        this.password = password;
    }

    public void setAddress(final String address) {
        this.address = address;
    }

    public void setCpf(final String cpf) {
        this.cpf = cpf;
    }

    public void setCEP(final String CEP) {
        this.CEP = CEP;
    }

    public void setPhone(final String phone) {
        this.phone = phone;
    }

    public void setAlreadyRecurrent(final Boolean alreadyRecurrent) {
        this.alreadyRecurrent = alreadyRecurrent;
    }

    public void setInFirstLogin(final Boolean inFirstLogin) {
        this.inFirstLogin = inFirstLogin;
    }

    public void setAvatarUrl(final String avatarUrl) {
        this.avatarUrl = avatarUrl;
    }

    public void setHasWhatsApp(final Boolean hasWhatsApp) {
        this.hasWhatsApp = hasWhatsApp;
    }

    public void setCreatedAt(final LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public void setUserType(final UserType userType) {
        this.userType = userType;
    }

    public User(final Integer id, final String name, final String lastName, final String email, final String password, final String address, final String cpf, final String CEP, final String phone, final Boolean alreadyRecurrent, final Boolean inFirstLogin, final String avatarUrl, final Boolean hasWhatsApp, final LocalDateTime createdAt, final UserType userType, final long sessionVersion) {
        this.sessionVersion = sessionVersion;
        this.id = id;
        this.name = name;
        this.lastName = lastName;
        this.email = email;
        this.password = password;
        this.address = address;
        this.cpf = cpf;
        this.CEP = CEP;
        this.phone = phone;
        this.alreadyRecurrent = alreadyRecurrent;
        this.inFirstLogin = inFirstLogin;
        this.avatarUrl = avatarUrl;
        this.hasWhatsApp = hasWhatsApp;
        this.createdAt = createdAt;
        this.userType = userType;
    }

    public User() {
    }
}
