package com.rmg.incident_management.dto.incident;

import com.rmg.incident_management.entity.IncidentStatus;
import com.rmg.incident_management.entity.Priority;
import jakarta.validation.constraints.*;

public record UpdateIncidentRequest(
        @NotBlank(message = "Incident details are required")
        @Size(max = 2000, message = "Details can be at most 2000 characters") String details,
        @NotNull(message = "Priority is required") Priority priority,
        @NotNull(message = "Status (OPEN, IN_PROGRESS or CLOSED) is required") IncidentStatus status
) {}