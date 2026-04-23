package com.petcare.service;

import com.petcare.dto.HealthRecordRequest;
import com.petcare.model.*;
import com.petcare.repository.HealthRecordRepository;
import com.petcare.repository.PetRepository;
import com.petcare.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class HealthRecordService {

    @Autowired
    private HealthRecordRepository healthRecordRepository;

    @Autowired
    private PetRepository petRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PawPointsService pawPointsService;

    public String addRecord(HealthRecordRequest request) {

        Optional<Pet> optionalPet = petRepository.findById(request.getPetId());
        if (optionalPet.isEmpty()) return "Pet not found";

        // Find vet by email instead of ID — more reliable
        Optional<User> optionalVet = userRepository.findByEmail(request.getVetEmail());
        if (optionalVet.isEmpty()) return "Vet not found";

        if (optionalVet.get().getRole() != Role.VET) {
            return "Only vets can add health records";
        }

        HealthRecord record = new HealthRecord();
        record.setPet(optionalPet.get());
        record.setVet(optionalVet.get());
        record.setDiagnosis(request.getDiagnosis());
        record.setTreatment(request.getTreatment());
        record.setMedicines(request.getMedicines());
        record.setNotes(request.getNotes());
        record.setVisitDate(request.getVisitDate());

        healthRecordRepository.save(record);

        pawPointsService.awardPoints(optionalVet.get(), 25, "Added health record");

        return "Health record added successfully";
    }

    public List<HealthRecord> getRecordsByPet(Long petId) {
        Optional<Pet> optionalPet = petRepository.findById(petId);
        if (optionalPet.isEmpty()) return List.of();
        return healthRecordRepository.findByPet(optionalPet.get());
    }

    public List<HealthRecord> getAllRecords() {
        return healthRecordRepository.findAll();
    }
}