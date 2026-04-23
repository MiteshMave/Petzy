package com.petcare.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "appointments")
public class Appointment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "pet_id", nullable = false)
    private Pet pet;

    // For VET appointments — links to independent vet
    @ManyToOne
    @JoinColumn(name = "vet_id")
    private User vet;

    // For HOSPITAL appointments — links to hospital
    @ManyToOne
    @JoinColumn(name = "hospital_id")
    private User hospital;

    // Tells us which type of provider was booked
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ProviderType providerType;

    @Column(nullable = false)
    private LocalDate appointmentDate;

    @Column(nullable = false)
    private LocalTime appointmentTime;

    private String reason;

    @Enumerated(EnumType.STRING)
    private AppointmentStatus status = AppointmentStatus.PENDING;

    private Integer priority = 3;

    // Only filled by VET after appointment — not for hospitals
    @Column(columnDefinition = "TEXT")
    private String prescriptionNote;

    private LocalDateTime createdAt = LocalDateTime.now();
}