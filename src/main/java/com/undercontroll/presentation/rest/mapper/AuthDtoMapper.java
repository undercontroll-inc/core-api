package com.undercontroll.presentation.rest.mapper;

import com.undercontroll.application.dto.auth.AuthUserCommand;
import com.undercontroll.presentation.rest.request.auth.AuthUserRequest;
import com.undercontroll.presentation.rest.response.auth.AuthUserResponse;
import com.undercontroll.application.dto.auth.AuthUserResult;
import com.undercontroll.presentation.rest.response.auth.RefreshTokenResponse;
import com.undercontroll.application.dto.auth.RefreshTokenResult;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, uses = UserDtoMapper.class)
public interface AuthDtoMapper {

    AuthUserCommand toInput(AuthUserRequest request);

    AuthUserResponse toResponse(AuthUserResult output);

    RefreshTokenResponse toResponse(RefreshTokenResult output);
}
