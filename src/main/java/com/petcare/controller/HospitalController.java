package com.petcare.controller;

import com.petcare.model.Appointment;
import com.petcare.model.AppointmentStatus;
import com.petcare.model.User;
import com.petcare.repository.UserRepository;
import com.petcare.service.AppointmentService;
import com.petcare.service.HospitalBoostService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/hospital")
public class HospitalController {

    @Autowired private AppointmentService appointmentService;
    @Autowired private UserRepository userRepository;
    @Autowired private HospitalBoostService hospitalBoostService;

    @GetMapping("/appointments")
    public ResponseEntity<List<Appointment>> getAppointments(@RequestParam String email) {
        return ResponseEntity.ok(appointmentService.getHospitalAppointments(email));
    }

    @PutMapping("/appointments/{id}/status")
    public ResponseEntity<String> updateStatus(
            @PathVariable Long id,
            @RequestParam AppointmentStatus status,
            @RequestParam String email) {
        return ResponseEntity.ok(appointmentService.updateStatus(id, status, email));
    }

    @GetMapping("/queue")
    public ResponseEntity<List<Appointment>> getQueue(@RequestParam String email) {
        return ResponseEntity.ok(appointmentService.getQueueForHospital(email));
    }

    @GetMapping("/profile")
    public ResponseEntity<?> getProfile(@RequestParam String email) {
        Optional<User> hospital = userRepository.findByEmail(email);
        if (hospital.isEmpty()) return ResponseEntity.notFound().build();
        User h = hospital.get();
        return ResponseEntity.ok(
                new java.util.HashMap<String, Object>() {{
                    put("name",            h.getName());
                    put("hospitalAddress", h.getHospitalAddress());
                    put("hospitalRegNumber", h.getHospitalRegNumber());
                    put("boostCredits",    h.getBoostCredits());
                    put("isVerified",      h.getIsVerified());
                    put("isApproved",      h.getIsApproved());
                    put("isAvailable",     h.getIsAvailable());
                    put("boostTier",
                            hospitalBoostService.getBoostTier(
                                    h.getBoostCredits()));
                }});
    }
}