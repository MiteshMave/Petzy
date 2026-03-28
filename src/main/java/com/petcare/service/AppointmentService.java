package com.petcare.service;

import com.petcare.dto.AppointmentRequest;
import com.petcare.model.*;
import com.petcare.repository.AppointmentRepository;
import com.petcare.repository.PetRepository;
import com.petcare.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class AppointmentService {

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private PetRepository petRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AppointmentScheduler appointmentScheduler;

    public String bookAppointment(AppointmentRequest request) {

        // Find pet
        Optional<Pet> optionalPet = petRepository.findById(request.getPetId());
        if (optionalPet.isEmpty()) {
            return "Pet not found";
        }

        // Find vet
        Optional<User> optionalVet = userRepository.findById(request.getVetId());
        if (optionalVet.isEmpty()) {
            return "Vet not found";
        }

        // Make sure the selected user is actually a VET
        if (optionalVet.get().getRole() != Role.VET) {
            return "Selected user is not a vet";
        }

        // Create appointment
        Appointment appointment = new Appointment();
        appointment.setPet(optionalPet.get());
        appointment.setVet(optionalVet.get());
        appointment.setAppointmentDate(request.getAppointmentDate());
        appointment.setAppointmentTime(request.getAppointmentTime());
        appointment.setReason(request.getReason());
        appointment.setPriority(request.getPriority() != null ? request.getPriority() : 3);

        // Save to database
        Appointment saved = appointmentRepository.save(appointment);

        // Add to OS priority queue
        appointmentScheduler.addToQueue(saved);

        return "Appointment booked successfully with priority " + saved.getPriority();
    }

    public List<Appointment> getMyAppointments(String ownerEmail) {
        Optional<User> owner = userRepository.findByEmail(ownerEmail);
        if (owner.isEmpty()) return List.of();
        return appointmentRepository.findByPet_Owner(owner.get());
    }

    public List<Appointment> getVetAppointments(String vetEmail) {
        Optional<User> vet = userRepository.findByEmail(vetEmail);
        if (vet.isEmpty()) return List.of();
        return appointmentRepository.findByVet(vet.get());
    }

    public String updateStatus(Long appointmentId, AppointmentStatus status) {
        Optional<Appointment> optional = appointmentRepository.findById(appointmentId);
        if (optional.isEmpty()) return "Appointment not found";

        Appointment appointment = optional.get();
        appointment.setStatus(status);
        appointmentRepository.save(appointment);
        return "Status updated to " + status;
    }

    public List<Appointment> getSchedulerQueue() {
        return appointmentScheduler.getScheduledQueue();
    }
}