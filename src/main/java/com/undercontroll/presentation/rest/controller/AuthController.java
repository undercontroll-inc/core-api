package com.undercontroll.presentation.rest.controller;

import com.undercontroll.presentation.rest.request.auth.AuthUserRequest;
import com.undercontroll.presentation.rest.response.auth.AuthUserResponse;
import com.undercontroll.presentation.rest.request.auth.RefreshTokenRequest;
import com.undercontroll.presentation.rest.response.auth.RefreshTokenResponse;
import com.undercontroll.presentation.rest.mapper.AuthDtoMapper;
import com.undercontroll.application.port.in.auth.AuthUserUseCase;
import com.undercontroll.application.port.in.auth.RefreshTokenUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class AuthController implements AuthApi {

    private final AuthUserUseCase authUserPort;
    private final RefreshTokenUseCase refreshTokenPort;
    private final AuthDtoMapper mapper;

    @Override
    public ResponseEntity<AuthUserResponse> login(AuthUserRequest request) {
        return ResponseEntity.ok(mapper.toResponse(authUserPort.execute(mapper.toInput(request))));
    }

    @Override
    public ResponseEntity<RefreshTokenResponse> refresh(RefreshTokenRequest request) {
        return ResponseEntity.ok(mapper.toResponse(refreshTokenPort.execute(request.refreshToken())));
    }
}
