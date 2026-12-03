package com.undercontroll.application.mapper;

import com.undercontroll.application.dto.auth.AuthUserRequest;
import com.undercontroll.application.dto.auth.AuthUserResponse;
import com.undercontroll.application.dto.auth.RefreshTokenResponse;
import com.undercontroll.application.port.in.auth.AuthUserUseCase;
import com.undercontroll.application.port.in.auth.RefreshTokenUseCase;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, uses = UserDtoMapper.class)
public interface AuthDtoMapper {

    AuthUserUseCase.Input toInput(AuthUserRequest request);

    AuthUserResponse toResponse(AuthUserUseCase.Output output);

    RefreshTokenResponse toResponse(RefreshTokenUseCase.Output output);
}
