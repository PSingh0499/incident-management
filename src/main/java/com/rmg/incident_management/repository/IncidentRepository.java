package com.rmg.incident_management.repository;

import com.rmg.incident_management.entity.Incident;
import com.rmg.incident_management.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface IncidentRepository extends JpaRepository<Incident, Long> {
    boolean existsByIncidentId(String incidentId);

    List<Incident> findByOwnerOrderByReportedAtDesc(User owner);

    Optional<Incident> findByIncidentIdAndOwner(String incidentId, User owner);

    List<Incident> findByOwnerAndIncidentIdContainingIgnoreCaseOrderByReportedAtDesc(User owner, String fragment);

    Optional<Incident> findFirstByOwnerAndPersonEmailIgnoreCaseOrderByReportedAtDesc(User owner, String email);

    Optional<Incident> findFirstByOwnerAndPersonPhoneOrderByReportedAtDesc(User owner, String phone);
}