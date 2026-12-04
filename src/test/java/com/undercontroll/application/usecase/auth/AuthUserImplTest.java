package com.undercontroll.application.usecase.auth;

import com.undercontroll.application.dto.auth.AuthUserCommand;
import com.undercontroll.application.dto.auth.AuthUserResult;
import com.undercontroll.application.port.out.GoogleAuthGateway;
import com.undercontroll.application.port.out.MetricName;
import com.undercontroll.application.port.out.MetricsGateway;
import com.undercontroll.application.port.out.PasswordHashGateway;
import com.undercontroll.application.port.out.RefreshTokenGateway;
import com.undercontroll.application.port.out.TokenGateway;
import com.undercontroll.domain.exception.InvalidAuthException;
import com.undercontroll.domain.model.User;
import com.undercontroll.application.dto.auth.AuthProvider;
import com.undercontroll.domain.model.auth.UserType;
import com.undercontroll.domain.repository.UserRepository;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthUserImplTest {

    @Mock
    private UserRepository userGateway;
    @Mock
    private PasswordHashGateway passwordEncoder;
    @Mock
    private TokenGateway tokenGateway;
    @Mock
    private RefreshTokenGateway refreshTokenGateway;
    @Mock
    private MetricsGateway metricsGateway;
    @Mock
    private GoogleAuthGateway googleAuthGateway;

    @InjectMocks
    private AuthUserService useCase;

    private final User user = User.builder()
            .id(42)
            .email("ana@x.com")
            .password("hash")
            .name("Ana")
            .userType(UserType.ADMINISTRATOR)
            .build();

    @Test
    @DisplayName("password login issues tokens for the user id and returns the user")
    void passwordLogin() {
        when(userGateway.findByEmail("ana@x.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("secret", "hash")).thenReturn(true);
        when(tokenGateway.generateToken("42", UserType.ADMINISTRATOR, 0L)).thenReturn("access");
        when(refreshTokenGateway.createRefreshToken(42, "ana@x.com", UserType.ADMINISTRATOR, 0L)).thenReturn("refresh");

        AuthUserResult output = useCase.execute(new AuthUserCommand(AuthProvider.PASSWORD, "ana@x.com", "secret", null));

        assertEquals("access", output.accessToken());
        assertEquals("refresh", output.refreshToken());
        assertEquals(42, output.user().id());
        verify(metricsGateway).increment(MetricName.LOGIN_SUCCESS);
    }

    @Test
    @DisplayName("google login verifies the id token against the email")
    void googleLogin() {
        when(userGateway.findByEmail("ana@x.com")).thenReturn(Optional.of(user));
        when(googleAuthGateway.verify("id-token", "ana@x.com")).thenReturn(true);
        when(tokenGateway.generateToken("42", UserType.ADMINISTRATOR, 0L)).thenReturn("access");

        AuthUserResult output = useCase.execute(new AuthUserCommand(AuthProvider.GOOGLE, "ana@x.com", null, "id-token"));

        assertEquals("access", output.accessToken());
    }

    @Test
    @DisplayName("unknown email, missing provider, wrong password and blank token fail the same way")
    void failures() {
        when(userGateway.findByEmail("nobody@x.com")).thenReturn(Optional.empty());
        when(userGateway.findByEmail("ana@x.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong", "hash")).thenReturn(false);

        assertThrows(InvalidAuthException.class, () -> useCase.execute(new AuthUserCommand(AuthProvider.PASSWORD, "nobody@x.com", "x", null)));
        assertThrows(InvalidAuthException.class, () -> useCase.execute(new AuthUserCommand(null, "ana@x.com", "x", null)));
        assertThrows(InvalidAuthException.class, () -> useCase.execute(new AuthUserCommand(AuthProvider.PASSWORD, "ana@x.com", "wrong", null)));
        assertThrows(InvalidAuthException.class, () -> useCase.execute(new AuthUserCommand(AuthProvider.PASSWORD, "ana@x.com", " ", null)));
        assertThrows(InvalidAuthException.class, () -> useCase.execute(new AuthUserCommand(AuthProvider.GOOGLE, "ana@x.com", null, " ")));

        verify(metricsGateway, org.mockito.Mockito.times(5)).increment(MetricName.LOGIN_FAILED);
        verify(tokenGateway, never()).generateToken(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.anyLong());
    }
}
