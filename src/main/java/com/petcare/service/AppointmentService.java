package com.petcare.service;

import com.petcare.dto.AppointmentRequest;
import com.petcare.model.*;
import com.petcare.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class AppointmentService {

    @Autowired private AppointmentRepository appointmentRepository;
    @Autowired private PetRepository petRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private AppointmentScheduler appointmentScheduler;
    @Autowired private PawPointsService pawPointsService;
    @Autowired private HospitalBoostService hospitalBoostService;
    @Autowired private VetSlotRepository vetSlotRepository;

    public String bookAppointment(AppointmentRequest request) {

        Optional<Pet> optPet = petRepository.findById(request.getPetId());
        if (optPet.isEmpty()) return "Pet not found";

        Optional<User> optProvider =
                userRepository.findById(request.getProviderId());
        if (optProvider.isEmpty()) return "Provider not found";

        User provider = optProvider.get();

        if (!Boolean.TRUE.equals(provider.getIsApproved()))
            return "This provider is pending verification";

        if (!Boolean.TRUE.equals(provider.getIsAvailable()))
            return "This provider is currently unavailable";

        // Check if the requested time slot is still free
        // Check if requested slot is free
        if (request.getAppointmentDate() != null &&
                request.getAppointmentTime() != null) {

            List<VetSlot> slots = vetSlotRepository
                    .findByProviderAndSlotDate(
                            provider, request.getAppointmentDate());

            // Find matching slot by comparing hour and minute only
            VetSlot matchedSlot = null;
            for (VetSlot s : slots) {
                if (s.getSlotTime().getHour() ==
                        request.getAppointmentTime().getHour() &&
                        s.getSlotTime().getMinute() ==
                                request.getAppointmentTime().getMinute()) {
                    matchedSlot = s;
                    break;
                }
            }

            if (matchedSlot != null) {
                if (Boolean.TRUE.equals(matchedSlot.getIsBooked())) {
                    return "This slot is already booked. " +
                            "Please choose another time.";
                }
                // Lock the slot immediately
                matchedSlot.setIsBooked(true);
                vetSlotRepository.save(matchedSlot);
            } else {
                // No slot defined by vet for this time — block booking
                return "No slot exists for this time. " +
                        "Please select from available slots.";
            }
        }

        Appointment appointment = new Appointment();
        appointment.setPet(optPet.get());
        appointment.setProviderType(request.getProviderType());
        appointment.setAppointmentDate(request.getAppointmentDate());
        appointment.setAppointmentTime(request.getAppointmentTime());
        appointment.setReason(request.getReason());
        appointment.setPriority(
                request.getPriority() != null ? request.getPriority() : 3);

        if (request.getProviderType() == ProviderType.VET) {
            if (provider.getRole() != Role.VET)
                return "Selected user is not a vet";
            appointment.setVet(provider);
        } else {
            if (provider.getRole() != Role.HOSPITAL)
                return "Selected user is not a hospital";
            appointment.setHospital(provider);
        }

        Appointment saved = appointmentRepository.save(appointment);
        appointmentScheduler.addToQueue(saved);

        User owner = optPet.get().getOwner();
        pawPointsService.awardPoints(owner, 30,
                "Booked appointment for " + optPet.get().getName());

        return "Appointment booked successfully with priority "
                + saved.getPriority();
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

    public List<Appointment> getHospitalAppointments(String hospitalEmail) {
        Optional<User> hospital = userRepository.findByEmail(hospitalEmail);
        if (hospital.isEmpty()) return List.of();
        return appointmentRepository.findByHospital(hospital.get());
    }

    public String updateStatus(Long id, AppointmentStatus status,
                               String providerEmail) {
        Optional<Appointment> optional = appointmentRepository.findById(id);
        if (optional.isEmpty()) return "Appointment not found";

        Appointment appointment = optional.get();

        // Prevent re-confirming
        if (status == AppointmentStatus.CONFIRMED &&
                appointment.getStatus() == AppointmentStatus.CONFIRMED) {
            return "Already confirmed";
        }

        Optional<User> provider = userRepository.findByEmail(providerEmail);

        // Block unverified vet from confirming
        if (provider.isPresent() &&
                provider.get().getRole() == Role.VET &&
                status == AppointmentStatus.CONFIRMED &&
                !Boolean.TRUE.equals(provider.get().getIsApproved())) {
            return "Your profile is pending verification. " +
                    "You cannot confirm appointments until approved.";
        }

        appointment.setStatus(status);
        appointmentRepository.save(appointment);

        if (provider.isPresent()) {
            User u = provider.get();
            if (u.getRole() == Role.HOSPITAL &&
                    status == AppointmentStatus.CONFIRMED) {
                hospitalBoostService.awardCredits(u, 10,
                        "Confirmed appointment");
            }
            if (u.getRole() == Role.VET &&
                    status == AppointmentStatus.CONFIRMED) {
                pawPointsService.awardPoints(u, 15,
                        "Confirmed appointment");
            }
        }

        return "Status updated to " + status;
    }

    public String addPrescription(Long appointmentId, String note, String vetEmail) {
        Optional<Appointment> optional = appointmentRepository.findById(appointmentId);
        if (optional.isEmpty()) return "Appointment not found";

        Appointment appointment = optional.get();
        if (appointment.getProviderType() != ProviderType.VET)
            return "Prescriptions only for vet appointments";

        appointment.setPrescriptionNote(note);
        appointmentRepository.save(appointment);

        // Award PawPoints to vet
        Optional<User> vet = userRepository.findByEmail(vetEmail);
        vet.ifPresent(v -> pawPointsService.awardPoints(v, 25, "Added prescription"));

        return "Prescription added successfully";
    }

    public List<Appointment> getSchedulerQueue() {
        return appointmentScheduler.getScheduledQueue();
    }

    public List<Appointment> getQueueForVet(String vetEmail) {
        Optional<User> vet = userRepository.findByEmail(vetEmail);
        if (vet.isEmpty()) return List.of();
        return appointmentScheduler.getQueueForVet(vet.get().getId());
    }

    public List<Appointment> getQueueForHospital(String hospitalEmail) {
        Optional<User> hospital = userRepository.findByEmail(hospitalEmail);
        if (hospital.isEmpty()) return List.of();
        return appointmentScheduler.getQueueForHospital(hospital.get().getId());
    }
}