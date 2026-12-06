package com.undercontroll.application.dto.auth;

public record ResetPasswordCommand(String newPassword, String currentPassword) {
}
