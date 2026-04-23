package com.petcare.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    private String phone;



    // VET only — their area of expertise
    @Column(name = "is_available")
    private Boolean isAvailable = true;

    @Column(name = "registration_number")
    private String registrationNumber;

    @Column(name = "is_approved")
    private Boolean isApproved = false;
    //Changes
    private String specialization;

    // HOSPITAL only — clinic details
    private String clinicName;          // VET — their optional practice name
    private String clinicAddress;       // VET — their optional practice location
    private String hospitalAddress;     // HOSPITAL only
    private String hospitalRegNumber;   // HOSPITAL only — license/reg number

    // HospitalBoost — for HOSPITAL role
    private Integer boostCredits = 0;
    private Boolean isVerified = false;

    // PawPoints — for PET_OWNER and VET roles
    private Integer pawPoints = 0;
    private Integer totalLifetimePoints = 0;

    @Enumerated(EnumType.STRING)
    private PawTier pawTier = PawTier.NEW_PAW;

    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "is_active", columnDefinition = "BIT(1) DEFAULT 1")
    private Boolean isActive = true;
}