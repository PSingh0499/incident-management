package com.rmg.incident_management.dto.incident;


import com.rmg.incident_management.entity.*;
import java.time.LocalDateTime;

public record IncidentResponse(
        String incidentId, ReporterType reporterType, String reportedBy,
        String personName, String personEmail, String personPhone, String personAddress,
        String details, LocalDateTime reportedAt, Priority priority, IncidentStatus status
) {}