package com.petcare.dto;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class AppointmentRequest {
    private Long petId;
    private Long vetId;
    private LocalDate appointmentDate;
    private LocalTime appointmentTime;
    private String reason;
    private Integer priority;
}