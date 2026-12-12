package com.rmg.incident_management.dto.user;

import jakarta.validation.constraints.*;
import com.rmg.incident_management.validation.StrongPassword;

public record RegisterRequest(
        @NotBlank(message = "Name is required") String name,

        @NotBlank(message = "Email is required")
        @Email(message = "Enter a valid email") String email,

        @NotBlank(message = "Phone is required")
        @Pattern(regexp = "^\\+?[0-9]{7,15}$", message = "Enter a valid phone number") String phone,

        @NotBlank(message = "Address is required") String address,
        @NotBlank(message = "Pincode is required") String pincode,
        @NotBlank(message = "City is required") String city,
        String state,
        @NotBlank(message = "Country is required") String country,

        @NotBlank(message = "Password is required")
        @StrongPassword
        String password,
        @NotBlank(message = "Confirm password is required") String confirmPassword
) {}