package com.rmg.incident_management.dto.user;

import jakarta.validation.constraints.*;

public record ResetPasswordRequest(
        @NotBlank(message = "Token is required") String token,

        @NotBlank(message = "Password is required")
        @Size(min = 8, max = 72, message = "Password must be between 8 and 72 characters")
        @Pattern(regexp = "^\\S+$", message = "no spaces allowed")
        @Pattern(regexp = "^(?=.*[a-z]).+$", message = "one lowercase letter")
        @Pattern(regexp = "^(?=.*[A-Z]).+$", message = "one uppercase letter")
        @Pattern(regexp = "^(?=.*\\d).+$", message = "one number")
        @Pattern(regexp = "^(?=.*[^A-Za-z0-9\\s]).+$", message = "one special symbol")
        String newPassword,

        @NotBlank(message = "Confirm password is required") String confirmPassword
) {}