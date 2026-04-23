package com.petcare.dto;

import com.petcare.model.Role;
import lombok.Data;

@Data
public class RegisterRequest {
    private String name;
    private String email;
    private String password;
    private Role role;
    private String phone;
    private String specialization;  // VET only
    private String clinicName;          // VET optional
    private String clinicAddress;       // VET optional
    private String hospitalAddress;     // HOSPITAL only
    private String hospitalRegNumber;   // HOSPITAL only
    private String registrationNumber; //for vet verify
}