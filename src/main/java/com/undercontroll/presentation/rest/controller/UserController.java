package com.undercontroll.presentation.rest.controller;

import com.undercontroll.application.port.in.user.PromoteUserUseCase;
import com.undercontroll.presentation.rest.request.auth.ResetPasswordRequest;
import com.undercontroll.presentation.rest.request.user.CreateUserRequest;
import com.undercontroll.presentation.rest.response.user.CreateUserResponse;
import com.undercontroll.presentation.rest.request.user.UpdateUserRequest;
import com.undercontroll.presentation.rest.response.user.UserDto;
import com.undercontroll.presentation.rest.mapper.UserDtoMapper;
import com.undercontroll.application.dto.user.UserType;
import com.undercontroll.application.port.in.auth.ResetPasswordUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;
import com.undercontroll.application.port.in.user.GetUserUseCase;
import com.undercontroll.application.port.in.user.DeleteUserUseCase;
import com.undercontroll.application.port.in.user.GetUsersUseCase;
import com.undercontroll.application.port.in.user.CreateUserUseCase;
import com.undercontroll.application.port.in.user.UpdateUserUseCase;

@RestController
@RequiredArgsConstructor
public class UserController implements UserApi {

    private final PromoteUserUseCase promoteUser;
    private final CreateUserUseCase createUserPort;
    private final UpdateUserUseCase updateUserPort;
    private final GetUsersUseCase getUsersPort;
    private final GetUserUseCase getUserPort;
    private final DeleteUserUseCase deleteUserPort;
    private final ResetPasswordUseCase resetPasswordPort;
    private final UserDtoMapper mapper;

    @Override
    public ResponseEntity<CreateUserResponse> createUser(CreateUserRequest request) {
        return ResponseEntity.status(201).body(mapper.toResponse(createUserPort.execute(mapper.toInput(request))));
    }

    @Override
    public ResponseEntity<Void> updateUser(UpdateUserRequest request, Integer userId) {
        updateUserPort.execute(userId, mapper.toInput(request));
        return ResponseEntity.ok().build();
    }

    @Override
    public ResponseEntity<List<UserDto>> getUsers(UserType type, Boolean hasEmail) {
        return ResponseEntity.ok(getUsersPort.execute(type, hasEmail).stream().map(mapper::toDto).toList());
    }

    @Override
    public ResponseEntity<UserDto> getUserById(Integer userId) {
        return getUserPort.execute(userId)
                .map(mapper::toDto)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @Override
    public ResponseEntity<Void> deleteUser(Integer userId) {
        deleteUserPort.execute(userId);
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<Void> promoteUser(Integer userId) {
        promoteUser.execute(userId);
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<Void> changePassword(ResetPasswordRequest request, Integer userId) {
        resetPasswordPort.execute(userId, mapper.toInput(request));
        return ResponseEntity.ok().build();
    }
}
