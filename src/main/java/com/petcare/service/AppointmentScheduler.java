package com.petcare.service;

import com.petcare.model.Appointment;
import com.petcare.model.ProviderType;
import com.petcare.repository.AppointmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.util.*;

@Component
public class AppointmentScheduler {

    @Autowired
    private AppointmentRepository appointmentRepository;

    private PriorityQueue<Appointment> schedulerQueue = new PriorityQueue<>(
            Comparator.comparingInt(Appointment::getPriority)
    );

    @EventListener(ApplicationReadyEvent.class)
    public void loadQueueOnStartup() {
        List<Appointment> all = appointmentRepository.findAll();
        schedulerQueue.clear();
        schedulerQueue.addAll(all);
        System.out.println("Scheduler queue loaded with " + all.size() + " appointments");
    }

    public void addToQueue(Appointment appointment) {
        schedulerQueue.offer(appointment);
    }

    // Full queue — Super Admin only
    public List<Appointment> getScheduledQueue() {
        List<Appointment> sorted = new ArrayList<>(schedulerQueue);
        sorted.sort(Comparator.comparingInt(Appointment::getPriority));
        return sorted;
    }

    // Filtered for Vet — their appointments only
    public List<Appointment> getQueueForVet(Long vetId) {
        List<Appointment> sorted = new ArrayList<>(schedulerQueue);
        sorted.removeIf(a -> a.getProviderType() != ProviderType.VET
                || a.getVet() == null
                || !a.getVet().getId().equals(vetId));
        sorted.sort(Comparator.comparingInt(Appointment::getPriority));
        return sorted;
    }

    // Filtered for Hospital — their appointments only
    public List<Appointment> getQueueForHospital(Long hospitalId) {
        List<Appointment> sorted = new ArrayList<>(schedulerQueue);
        sorted.removeIf(a -> a.getProviderType() != ProviderType.HOSPITAL
                || a.getHospital() == null
                || !a.getHospital().getId().equals(hospitalId));
        sorted.sort(Comparator.comparingInt(Appointment::getPriority));
        return sorted;
    }

    @Scheduled(fixedRate = 60000)
    public void processNext() {
        Appointment next = schedulerQueue.poll();
        if (next != null) {
            System.out.println("Processing appointment ID: " + next.getId()
                    + " | Priority: " + next.getPriority());
        }
    }
}