package com.petcare.controller;

import com.petcare.dto.AppointmentRequest;
import com.petcare.model.Appointment;
import com.petcare.model.AppointmentStatus;
import com.petcare.service.AppointmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {

    @Autowired
    private AppointmentService appointmentService;

    @PostMapping("/book")
    public ResponseEntity<String> book(@RequestBody AppointmentRequest request) {
        String result = appointmentService.bookAppointment(request);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/my")
    public ResponseEntity<List<Appointment>> myAppointments(@RequestParam String email) {
        return ResponseEntity.ok(appointmentService.getMyAppointments(email));
    }

    @GetMapping("/vet")
    public ResponseEntity<List<Appointment>> vetAppointments(@RequestParam String email) {
        return ResponseEntity.ok(appointmentService.getVetAppointments(email));
    }

    @PutMapping("/status/{id}")
    public ResponseEntity<String> updateStatus(
            @PathVariable Long id,
            @RequestParam AppointmentStatus status) {
        return ResponseEntity.ok(appointmentService.updateStatus(id, status));
    }

    @GetMapping("/queue")
    public ResponseEntity<List<Appointment>> getQueue() {
        return ResponseEntity.ok(appointmentService.getSchedulerQueue());
    }
}