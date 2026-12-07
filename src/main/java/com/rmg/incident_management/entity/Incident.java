package com.rmg.incident_management.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "incidents")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Incident {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, updatable = false, length = 20)
    private String incidentId;               // e.g. RMG345712026

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ReporterType reporterType;       // ENTERPRISE or GOVERNMENT

    // details of the person reporting the incident
    @Column(nullable = false) private String personName;
    @Column(nullable = false) private String personEmail;
    @Column(nullable = false) private String personPhone;
    private String personAddress;

    @Column(nullable = false, length = 2000)
    private String details;

    @Column(nullable = false, updatable = false)
    private LocalDateTime reportedAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Priority priority;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private IncidentStatus status = IncidentStatus.OPEN;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User owner;                      // the logged-in user who created it
}