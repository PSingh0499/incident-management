package com.rmg.incident_management.controller;

import com.rmg.incident_management.dto.incident.CreateIncidentRequest;
import com.rmg.incident_management.dto.incident.IncidentResponse;
import com.rmg.incident_management.dto.incident.ReporterDetailsResponse;
import com.rmg.incident_management.dto.incident.UpdateIncidentRequest;
import com.rmg.incident_management.service.IncidentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/incidents")
@RequiredArgsConstructor
public class IncidentController {

    private final IncidentService incidentService;

    @PostMapping
    public ResponseEntity<IncidentResponse> create(Authentication auth,
                                                   @Valid @RequestBody CreateIncidentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(incidentService.create(auth.getName(), request));
    }

    @GetMapping
    public List<IncidentResponse> listMine(Authentication auth) {
        return incidentService.listMine(auth.getName());
    }

    @GetMapping("/search")
    public List<IncidentResponse> search(Authentication auth, @RequestParam String incidentId) {
        return incidentService.searchMine(auth.getName(), incidentId);
    }

    @GetMapping("/reporter-details")
    public ReporterDetailsResponse reporterDetails(
            Authentication auth,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String phone) {

        if ((email == null || email.isBlank()) &&
                (phone == null || phone.isBlank())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Please provide either email or phone"
            );
        }

        return incidentService.findPreviousReporter(auth.getName(), email, phone);
    }

    @GetMapping("/{incidentId}")
    public IncidentResponse getOne(Authentication auth, @PathVariable String incidentId) {
        return incidentService.getMine(auth.getName(), incidentId);
    }

    @PutMapping("/{incidentId}")
    public IncidentResponse update(Authentication auth, @PathVariable String incidentId,
                                   @Valid @RequestBody UpdateIncidentRequest request) {
        return incidentService.update(auth.getName(), incidentId, request);
    }
}