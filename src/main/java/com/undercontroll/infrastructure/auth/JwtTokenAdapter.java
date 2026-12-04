package com.undercontroll.infrastructure.auth;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTCreationException;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.exceptions.TokenExpiredException;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.undercontroll.application.dto.auth.AccessTokenClaims;
import com.undercontroll.application.exception.TokenGenerationException;
import com.undercontroll.application.port.out.TokenGateway;
import com.undercontroll.domain.exception.InvalidTokenException;
import com.undercontroll.domain.model.auth.UserType;
import com.undercontroll.infrastructure.persistence.repository.UserJpaRepository;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Slf4j
@RequiredArgsConstructor
@Component
public class JwtTokenAdapter implements TokenGateway {

    private final UserJpaRepository users;

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.access-token-expiration-minutes:15}")
    private long accessTokenExpirationMinutes;

    @Override
    public String generateToken(String userId, UserType userType, long sessionVersion) {
        try{
            Algorithm algorithm = Algorithm.HMAC256(secret);

            return JWT.create()
                    .withIssuer("undercontroll")
                    .withClaim("roles", userType.name())
                    .withClaim("sessionVersion", sessionVersion)
                    .withSubject(userId)
                    .withExpiresAt(Instant.now().plusSeconds(accessTokenExpirationMinutes * 60))
                    .sign(algorithm);
        } catch (JWTCreationException exception) {
            log.error("JWT generation failed");
            throw new TokenGenerationException("Error while generating token " + exception.getMessage());
        }
    }

    @Override
    public AccessTokenClaims validateToken(String token) {
        DecodedJWT decoded = verify(token);
        int id;
        try {
            id = Integer.parseInt(decoded.getSubject());
        } catch (NumberFormatException ex) {
            throw new InvalidTokenException("Invalid session");
        }
        AccountSessionState user = users.findSessionState(id).orElseThrow(() -> new InvalidTokenException("Invalid session"));
        var version = decoded.getClaim("sessionVersion");
        Long expected = version.isMissing() ? Long.valueOf(0) : version.asLong();
        if (expected == null || expected != user.version()
                || !user.role().name().equals(decoded.getClaim("roles").asString())) {
            throw new InvalidTokenException("Invalid session");
        }
        return new AccessTokenClaims(decoded.getSubject(), user.role().name(), Boolean.TRUE.equals(user.firstLogin()));
    }

    private DecodedJWT verify(String token) {
        if (token == null || token.isBlank()) {
            throw new InvalidTokenException("Invalid token");
        }

        try {
            Algorithm algorithm = Algorithm.HMAC256(secret);

            return JWT.require(algorithm)
                    .withIssuer("undercontroll")
                    .build()
                    .verify(token);
        } catch (TokenExpiredException e) {
            log.debug("Access token expired");
            throw new InvalidTokenException("Access token has expired", InvalidTokenException.TOKEN_EXPIRED);
        } catch (JWTVerificationException e) {
            log.debug("Access token invalid");
            throw new InvalidTokenException("Invalid token");
        }
    }
}
