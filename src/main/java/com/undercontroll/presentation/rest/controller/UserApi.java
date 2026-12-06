package com.undercontroll.presentation.rest.controller;

import io.swagger.v3.oas.annotations.responses.ApiResponse;

import com.undercontroll.presentation.rest.controller.doc.DeleteApiResponses;
import com.undercontroll.presentation.rest.controller.doc.GetApiResponses;
import com.undercontroll.presentation.rest.controller.doc.PatchApiResponses;
import com.undercontroll.presentation.rest.controller.doc.PostApiResponses;
import com.undercontroll.presentation.rest.request.auth.ResetPasswordRequest;
import com.undercontroll.presentation.rest.request.user.CreateUserRequest;
import com.undercontroll.presentation.rest.response.user.CreateUserResponse;
import com.undercontroll.presentation.rest.request.user.UpdateUserRequest;
import com.undercontroll.presentation.rest.response.user.UserDto;
import com.undercontroll.application.dto.user.UserType;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Users", description = "User management APIs")
@RequestMapping(value = "/v1/api/users")
public interface UserApi {

    @Operation(summary = "Create a customer. Public registration uses the supplied password. Staff registration uses the phone for first login.")
    @PostApiResponses
    @PostMapping
    ResponseEntity<CreateUserResponse> createUser(@RequestBody CreateUserRequest request);

    @Operation(summary = "Edit own profile or edit as administrator. Role and password changes require dedicated operations.")
    @PatchApiResponses
    @SecurityRequirement(name = "Bearer Authentication")
    @PatchMapping("/{userId}")
    ResponseEntity<Void> updateUser(
            @RequestBody UpdateUserRequest request,
            @PathVariable @Parameter(example = "1") Integer userId
    );

    @Operation(summary = "List users, optionally filtered by type")
    @GetApiResponses
    @SecurityRequirement(name = "Bearer Authentication")
    @GetMapping
    ResponseEntity<List<UserDto>> getUsers(
            @RequestParam(required = false) @Parameter(description = "Filter by user type") UserType type,
            @RequestParam(required = false) @Parameter(description = "When type=CUSTOMER, filter to customers that have an email registered") Boolean hasEmail
    );

    @Operation(summary = "Get a user by id")
    @GetApiResponses
    @SecurityRequirement(name = "Bearer Authentication")
    @GetMapping("/{userId}")
    ResponseEntity<UserDto> getUserById(@PathVariable @Parameter(example = "1") Integer userId);

    @Operation(summary = "Delete a user")
    @DeleteApiResponses
    @SecurityRequirement(name = "Bearer Authentication")
    @DeleteMapping("/{userId}")
    ResponseEntity<Void> deleteUser(@PathVariable @Parameter(example = "1") Integer userId);

    @Operation(summary = "Grant administrator access to an existing user (administrator only)")
    @ApiResponse(responseCode = "204", description = "Administrative access granted or already present")
    @SecurityRequirement(name = "Bearer Authentication")
    @PatchMapping("/{userId}/role")
    ResponseEntity<Void> promoteUser(@PathVariable Integer userId);

    @Operation(summary = "Change own password. Current password is required after first login. Sign in again on success.")
    @PatchApiResponses
    @SecurityRequirement(name = "Bearer Authentication")
    @PatchMapping("/{userId}/password")
    ResponseEntity<Void> changePassword(
            @RequestBody ResetPasswordRequest request,
            @PathVariable @Parameter(example = "1") Integer userId
    );
}
