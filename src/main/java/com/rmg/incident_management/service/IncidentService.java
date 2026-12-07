package com.rmg.incident_management.service;

import com.rmg.incident_management.dto.incident.CreateIncidentRequest;
import com.rmg.incident_management.dto.incident.IncidentResponse;
import com.rmg.incident_management.dto.incident.ReporterDetailsResponse;
import com.rmg.incident_management.dto.incident.UpdateIncidentRequest;
import com.rmg.incident_management.entity.*;
import com.rmg.incident_management.exception.IncidentClosedException;
import com.rmg.incident_management.exception.ResourceNotFoundException;
import com.rmg.incident_management.repository.IncidentRepository;
import com.rmg.incident_management.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.Year;
import java.util.List;

@Service
@RequiredArgsConstructor
public class IncidentService {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final IncidentRepository incidentRepository;
    private final UserRepository userRepository;

    @Transactional
    public IncidentResponse create(String userEmail, CreateIncidentRequest req) {
        User owner = getUser(userEmail);
        Incident incident = Incident.builder()
                .incidentId(generateUniqueIncidentId())
                .reporterType(req.reporterType())
                .personName(req.personName().trim())
                .personEmail(req.personEmail().trim().toLowerCase())
                .personPhone(req.personPhone())
                .personAddress(req.personAddress())
                .details(req.details().trim())
                .priority(req.priority())
                .status(IncidentStatus.OPEN)
                .reportedAt(LocalDateTime.now())
                .owner(owner)
                .build();
        return toResponse(incidentRepository.save(incident));
    }

    @Transactional(readOnly = true)
    public List<IncidentResponse> listMine(String userEmail) {
        return incidentRepository.findByOwnerOrderByReportedAtDesc(getUser(userEmail))
                .stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public IncidentResponse getMine(String userEmail, String incidentId) {
        return toResponse(findOwned(userEmail, incidentId));
    }

    @Transactional(readOnly = true)
    public List<IncidentResponse> searchMine(String userEmail, String fragment) {
        return incidentRepository
                .findByOwnerAndIncidentIdContainingIgnoreCaseOrderByReportedAtDesc(getUser(userEmail), fragment.trim())
                .stream().map(this::toResponse).toList();
    }

    @Transactional
    public IncidentResponse update(String userEmail, String incidentId, UpdateIncidentRequest req) {
        Incident incident = findOwned(userEmail, incidentId);
        if (incident.getStatus() == IncidentStatus.CLOSED) {
            throw new IncidentClosedException("Closed incidents cannot be edited");
        }
        incident.setDetails(req.details().trim());
        incident.setPriority(req.priority());
        incident.setStatus(req.status());
        return toResponse(incidentRepository.save(incident));
    }

    /** Auto-fill: latest reporter details this user entered for the given email or phone. */
    @Transactional(readOnly = true)
    public ReporterDetailsResponse findPreviousReporter(String userEmail, String email, String phone) {
        User owner = getUser(userEmail);
        Incident found = null;
        if (email != null && !email.isBlank()) {
            found = incidentRepository
                    .findFirstByOwnerAndPersonEmailIgnoreCaseOrderByReportedAtDesc(owner, email.trim())
                    .orElse(null);
        }
        if (found == null && phone != null && !phone.isBlank()) {
            found = incidentRepository
                    .findFirstByOwnerAndPersonPhoneOrderByReportedAtDesc(owner, phone.trim())
                    .orElse(null);
        }
        if (found == null) {
            throw new ResourceNotFoundException("No previous reporter found");
        }
        return new ReporterDetailsResponse(found.getReporterType(), found.getPersonName(),
                found.getPersonEmail(), found.getPersonPhone(), found.getPersonAddress());
    }

    // ---- helpers ----

    private User getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    /** Looks up by incident ID AND owner, so another user's incident looks like "not found". */
    private Incident findOwned(String userEmail, String incidentId) {
        return incidentRepository.findByIncidentIdAndOwner(incidentId.trim().toUpperCase(), getUser(userEmail))
                .orElseThrow(() -> new ResourceNotFoundException("Incident not found"));
    }

    /** RMG + random 5-digit number + current year, checked for uniqueness. */
    private String generateUniqueIncidentId() {
        int year = Year.now().getValue();
        for (int attempt = 0; attempt < 20; attempt++) {
            String candidate = "RMG" + (10000 + RANDOM.nextInt(90000)) + year;
            if (!incidentRepository.existsByIncidentId(candidate)) {
                return candidate;
            }
        }
        throw new IllegalStateException("Could not generate a unique incident ID, please retry");
    }

    private IncidentResponse toResponse(Incident i) {
        return new IncidentResponse(i.getIncidentId(), i.getReporterType(), i.getOwner().getName(),
                i.getPersonName(), i.getPersonEmail(), i.getPersonPhone(), i.getPersonAddress(),
                i.getDetails(), i.getReportedAt(), i.getPriority(), i.getStatus());
    }
}