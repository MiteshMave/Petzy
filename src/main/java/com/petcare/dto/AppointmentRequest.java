package com.petcare.dto;

import com.petcare.model.ProviderType;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class AppointmentRequest {
    private Long petId;
    private Long providerId;
    private ProviderType providerType;
    private LocalDate appointmentDate;
    private LocalTime appointmentTime;
    private String reason;
    private Integer priority;
}