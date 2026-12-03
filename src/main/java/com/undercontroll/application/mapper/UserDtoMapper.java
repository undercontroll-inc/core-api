package com.undercontroll.application.mapper;

import com.undercontroll.application.dto.auth.ResetPasswordRequest;
import com.undercontroll.application.dto.user.CreateUserRequest;
import com.undercontroll.application.dto.user.CreateUserResponse;
import com.undercontroll.application.dto.user.UpdateUserRequest;
import com.undercontroll.application.dto.user.UserDto;
import com.undercontroll.application.port.in.auth.ResetPasswordUseCase;
import com.undercontroll.application.port.in.user.CreateUserUseCase;
import com.undercontroll.application.port.in.user.UpdateUserUseCase;
import com.undercontroll.application.dto.user.UserOutput;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface UserDtoMapper {

    UserDto toDto(UserOutput output);

    CreateUserUseCase.Input toInput(CreateUserRequest request);

    UpdateUserUseCase.Input toInput(UpdateUserRequest request);

    ResetPasswordUseCase.Input toInput(ResetPasswordRequest request);

    CreateUserResponse toResponse(CreateUserUseCase.Output output);
}
