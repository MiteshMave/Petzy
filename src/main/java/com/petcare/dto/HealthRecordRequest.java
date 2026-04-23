package com.petcare.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class HealthRecordRequest {
    private Long petId;
    private String vetEmail;
    private String diagnosis;
    private String treatment;
    private String medicines;
    private String notes;
    private LocalDate visitDate;
}