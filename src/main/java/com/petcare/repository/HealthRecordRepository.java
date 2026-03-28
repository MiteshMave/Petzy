package com.petcare.repository;

import com.petcare.model.HealthRecord;
import com.petcare.model.Pet;
import com.petcare.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface HealthRecordRepository extends JpaRepository<HealthRecord, Long> {
    List<HealthRecord> findByPet(Pet pet);
    List<HealthRecord> findByVet(User vet);
}