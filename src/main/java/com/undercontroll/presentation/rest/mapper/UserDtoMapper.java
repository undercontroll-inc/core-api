package com.undercontroll.presentation.rest.mapper;

import com.undercontroll.application.dto.auth.ResetPasswordCommand;
import com.undercontroll.presentation.rest.request.auth.ResetPasswordRequest;
import com.undercontroll.application.dto.user.CreateUserCommand;
import com.undercontroll.presentation.rest.request.user.CreateUserRequest;
import com.undercontroll.presentation.rest.response.user.CreateUserResponse;
import com.undercontroll.application.dto.user.CreateUserResult;
import com.undercontroll.application.dto.user.UpdateUserCommand;
import com.undercontroll.presentation.rest.request.user.UpdateUserRequest;
import com.undercontroll.presentation.rest.response.user.UserDto;
import com.undercontroll.application.dto.user.UserOutput;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface UserDtoMapper {

    UserDto toDto(UserOutput output);

    CreateUserCommand toInput(CreateUserRequest request);

    UpdateUserCommand toInput(UpdateUserRequest request);

    ResetPasswordCommand toInput(ResetPasswordRequest request);

    CreateUserResponse toResponse(CreateUserResult output);
}
