package com.rmg.incident_management.dto.incident;

import com.rmg.incident_management.entity.ReporterType;

public record ReporterDetailsResponse(ReporterType reporterType, String personName,
                                      String personEmail, String personPhone, String personAddress) {}
