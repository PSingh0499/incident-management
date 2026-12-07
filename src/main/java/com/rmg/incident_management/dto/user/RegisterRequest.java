package com.rmg.incident_management.dto.user;

import jakarta.validation.constraints.*;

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
//        @Pattern(regexp = "^(?=.[a-z])(?=.[A-Z])(?=.*\\d).{8,}$",
//                message = "Password must be 8+ characters with an uppercase letter, a lowercase letter and a number")
        @Size(min = 8, max = 72, message = "Password must be between 8 and 72 characters")
        @Pattern(regexp = "^\\S+$", message = "no spaces allowed")
        @Pattern(regexp = "^(?=.*[a-z]).+$", message = "one lowercase letter")
        @Pattern(regexp = "^(?=.*[A-Z]).+$", message = "one uppercase letter")
        @Pattern(regexp = "^(?=.*\\d).+$", message = "one number")
        @Pattern(regexp = "^(?=.*[^A-Za-z0-9\\s]).+$", message = "one special symbol (e.g. @ # $ % ! &)")
        String password,
        @NotBlank(message = "Confirm password is required") String confirmPassword
) {}