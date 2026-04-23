package com.petcare.controller;

import com.petcare.dto.HealthRecordRequest;
import com.petcare.model.HealthRecord;
import com.petcare.model.User;
import com.petcare.repository.HealthRecordRepository;
import com.petcare.repository.UserRepository;
import com.petcare.service.HealthRecordService;
import com.petcare.service.PawPointsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/health-records")
public class HealthRecordController {

    @Autowired
    private HealthRecordService healthRecordService;

    @Autowired
    private HealthRecordRepository healthRecordRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PawPointsService pawPointsService;

    @PostMapping("/add")
    public ResponseEntity<String> addRecord(@RequestBody HealthRecordRequest request) {
        String result = healthRecordService.addRecord(request);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/pet/{petId}")
    public ResponseEntity<List<HealthRecord>> getByPet(@PathVariable Long petId) {
        return ResponseEntity.ok(healthRecordService.getRecordsByPet(petId));
    }

    @GetMapping("/vet")
    public ResponseEntity<List<HealthRecord>> getByVet(@RequestParam String email) {
        Optional<User> vet = userRepository.findByEmail(email);
        if (vet.isEmpty()) return ResponseEntity.ok(List.of());
        return ResponseEntity.ok(healthRecordRepository.findByVet(vet.get()));
    }

    @GetMapping("/all")
    public ResponseEntity<List<HealthRecord>> getAll() {
        return ResponseEntity.ok(healthRecordService.getAllRecords());
    }
}