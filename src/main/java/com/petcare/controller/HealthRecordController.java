package com.petcare.controller;

import com.petcare.dto.HealthRecordRequest;
import com.petcare.model.HealthRecord;
import com.petcare.service.HealthRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/health-records")
public class HealthRecordController {

    @Autowired
    private HealthRecordService healthRecordService;

    @PostMapping("/add")
    public ResponseEntity<String> addRecord(@RequestBody HealthRecordRequest request) {
        String result = healthRecordService.addRecord(request);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/pet/{petId}")
    public ResponseEntity<List<HealthRecord>> getByPet(@PathVariable Long petId) {
        return ResponseEntity.ok(healthRecordService.getRecordsByPet(petId));
    }

    @GetMapping("/all")
    public ResponseEntity<List<HealthRecord>> getAll() {
        return ResponseEntity.ok(healthRecordService.getAllRecords());
    }
}