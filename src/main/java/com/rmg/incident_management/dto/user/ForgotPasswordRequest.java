package com.rmg.incident_management.dto.user;

import jakarta.validation.constraints.*;

public record ForgotPasswordRequest(@NotBlank @Email String email) {}