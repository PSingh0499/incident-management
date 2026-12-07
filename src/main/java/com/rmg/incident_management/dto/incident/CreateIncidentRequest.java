package com.rmg.incident_management.dto.incident;

import com.rmg.incident_management.entity.Priority;
import com.rmg.incident_management.entity.ReporterType;
import jakarta.validation.constraints.*;

public record CreateIncidentRequest(
        @NotNull(message = "Reporter type (ENTERPRISE or GOVERNMENT) is required") ReporterType reporterType,
        @NotBlank(message = "Person name is required") String personName,
        @NotBlank(message = "Person email is required") @Email(message = "Enter a valid email") String personEmail,
        @NotBlank(message = "Person phone is required")
        @Pattern(regexp = "^\\+?[0-9]{7,15}$", message = "Enter a valid phone number") String personPhone,
        String personAddress,
        @NotBlank(message = "Incident details are required")
        @Size(max = 2000, message = "Details can be at most 2000 characters") String details,
        @NotNull(message = "Priority (HIGH, MEDIUM or LOW) is required") Priority priority
) {}