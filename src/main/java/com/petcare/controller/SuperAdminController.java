package com.petcare.controller;

import com.petcare.model.*;
import com.petcare.repository.*;
import com.petcare.service.AppointmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/superadmin")
public class SuperAdminController {

    @Autowired private UserRepository userRepository;
    @Autowired private PetRepository petRepository;
    @Autowired private AppointmentRepository appointmentRepository;
    @Autowired private AppointmentService appointmentService;
    @GetMapping("/users")
    public ResponseEntity<List<User>> getAllUsers() {
        List<User> all = userRepository.findAll();
        all.removeIf(u -> u.getRole() == Role.SUPER_ADMIN);
        return ResponseEntity.ok(all);
    }
    @GetMapping("/hospitals")
    public ResponseEntity<List<User>> getAllHospitals() {
        return ResponseEntity.ok(userRepository.findByRole(Role.HOSPITAL));
    }

    @GetMapping("/vets")
    public ResponseEntity<List<User>> getAllVets() {
        return ResponseEntity.ok(userRepository.findByRole(Role.VET));
    }

    @GetMapping("/appointments")
    public ResponseEntity<List<Appointment>> getAllAppointments() {
        return ResponseEntity.ok(appointmentRepository.findAll());
    }

    @GetMapping("/global-queue")
    public ResponseEntity<List<Appointment>> getGlobalQueue() {
        return ResponseEntity.ok(appointmentService.getSchedulerQueue());
    }

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalUsers", userRepository.count());
        stats.put("totalPets", petRepository.count());
        stats.put("totalAppointments", appointmentRepository.count());
        stats.put("totalHospitals", userRepository.findByRole(Role.HOSPITAL).size());
        stats.put("totalVets", userRepository.findByRole(Role.VET).size());
        stats.put("totalOwners", userRepository.findByRole(Role.PET_OWNER).size());
        return ResponseEntity.ok(stats);
    }

    @PutMapping("/users/{id}/deactivate")
    public ResponseEntity<String> deactivateUser(@PathVariable Long id) {
        Optional<User> userOpt = userRepository.findById(id);
        if (userOpt.isEmpty())
            return ResponseEntity.ok("User not found");
        userOpt.get().setIsActive(false);
        userRepository.save(userOpt.get());
        return ResponseEntity.ok("User disabled successfully");
    }

    @PutMapping("/users/{id}/activate")
    public ResponseEntity<String> activateUser(@PathVariable Long id) {
        Optional<User> userOpt = userRepository.findById(id);
        if (userOpt.isEmpty())
            return ResponseEntity.ok("User not found");
        userOpt.get().setIsActive(true);
        userRepository.save(userOpt.get());
        return ResponseEntity.ok("User activated successfully");
    }
}