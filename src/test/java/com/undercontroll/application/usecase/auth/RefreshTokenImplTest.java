package com.undercontroll.application.usecase.auth;

import com.undercontroll.application.dto.auth.RefreshTokenResult;
import com.undercontroll.application.port.out.RefreshTokenData;
import com.undercontroll.application.port.out.RefreshTokenGateway;
import com.undercontroll.application.port.out.TokenGateway;
import com.undercontroll.domain.model.auth.UserType;
import java.time.Instant;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RefreshTokenImplTest {

    @Mock
    private RefreshTokenGateway refreshTokenGateway;

    @Mock
    private TokenGateway tokenGateway;

    @InjectMocks
    private RefreshTokenService useCase;

    @Test
    @DisplayName("consumes the presented refresh token, then issues a new pair")
    void rotatesRefreshTokenWithoutRevokingOtherSessions() {
        RefreshTokenData current = new RefreshTokenData(
                "old-refresh",
                42,
                "user@example.com",
                UserType.CUSTOMER.name(),
                Instant.now().plusSeconds(3600)
        );

        when(refreshTokenGateway.consumeRefreshToken("old-refresh")).thenReturn(current);
        when(refreshTokenGateway.createRefreshToken(42, "user@example.com", UserType.CUSTOMER))
                .thenReturn("new-refresh");
        when(tokenGateway.generateToken("42", UserType.CUSTOMER)).thenReturn("new-access");

        RefreshTokenResult response = useCase.execute("old-refresh");

        assertThat(response.accessToken()).isEqualTo("new-access");
        assertThat(response.refreshToken()).isEqualTo("new-refresh");
        verify(refreshTokenGateway).consumeRefreshToken("old-refresh");
        verify(refreshTokenGateway).createRefreshToken(42, "user@example.com", UserType.CUSTOMER);
        verify(tokenGateway).generateToken("42", UserType.CUSTOMER);
        verifyNoMoreInteractions(refreshTokenGateway);
    }
}
