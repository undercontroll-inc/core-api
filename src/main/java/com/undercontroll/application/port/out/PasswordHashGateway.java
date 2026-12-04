package com.undercontroll.application.port.out;

public interface PasswordHashGateway {
    String encode(CharSequence password);

    boolean matches(CharSequence password, String encodedPassword);
}
