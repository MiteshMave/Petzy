package com.petcare.repository;

import com.petcare.model.Appointment;
import com.petcare.model.AppointmentStatus;
import com.petcare.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    List<Appointment> findByVet(User vet);
    List<Appointment> findByHospital(User hospital);
    List<Appointment> findByPet_Owner(User owner);
    List<Appointment> findByStatus(AppointmentStatus status);
    List<Appointment> findByVet_Id(Long vetId);
    List<Appointment> findByHospital_Id(Long hospitalId);
}