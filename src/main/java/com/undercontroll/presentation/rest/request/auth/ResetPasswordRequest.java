package com.undercontroll.presentation.rest.request.auth;

import io.swagger.v3.oas.annotations.media.Schema;

public record ResetPasswordRequest(
        String newPassword,
        @Schema(description = "Required after first login", format = "password") String currentPassword
) {
}
