package com.undercontroll.application.mapper;

import com.undercontroll.application.dto.auth.AuthUserCommand;
import com.undercontroll.application.dto.auth.AuthUserRequest;
import com.undercontroll.application.dto.auth.AuthUserResponse;
import com.undercontroll.application.dto.auth.AuthUserResult;
import com.undercontroll.application.dto.auth.RefreshTokenResponse;
import com.undercontroll.application.dto.auth.RefreshTokenResult;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, uses = UserDtoMapper.class)
public interface AuthDtoMapper {

    AuthUserCommand toInput(AuthUserRequest request);

    AuthUserResponse toResponse(AuthUserResult output);

    RefreshTokenResponse toResponse(RefreshTokenResult output);
}
