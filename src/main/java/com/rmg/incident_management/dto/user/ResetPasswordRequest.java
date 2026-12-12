package com.rmg.incident_management.dto.user;

import com.rmg.incident_management.validation.StrongPassword;
import jakarta.validation.constraints.*;

public record ResetPasswordRequest(
        @NotBlank(message = "Token is required") String token,

        @NotBlank(message = "Password is required")
        @StrongPassword
        String newPassword,

        @NotBlank(message = "Confirm password is required") String confirmPassword
) {}