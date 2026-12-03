package com.undercontroll.infrastructure.auth;

import com.undercontroll.application.port.out.PasswordHashGateway;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class PasswordHashGatewayAdapter implements PasswordHashGateway {

    private final PasswordEncoder encoder;

    public PasswordHashGatewayAdapter(PasswordEncoder encoder) {
        this.encoder = encoder;
    }

    @Override
    public String encode(CharSequence password) {
        return encoder.encode(password);
    }

    @Override
    public boolean matches(CharSequence password, String encodedPassword) {
        return encoder.matches(password, encodedPassword);
    }
}
