package com.undercontroll.presentation.rest.request.auth;



public record ResetPasswordRequest(
        String newPassword,
        boolean inFirstLogin
) {
}
