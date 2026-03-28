package com.petcare.service;

import com.petcare.model.Appointment;
import com.petcare.repository.AppointmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

@Component
public class AppointmentScheduler {

    @Autowired
    private AppointmentRepository appointmentRepository;

    private PriorityQueue<Appointment> schedulerQueue = new PriorityQueue<>(
            Comparator.comparingInt(Appointment::getPriority)
    );

    // This runs automatically when app starts
    // Loads all existing appointments from DB into the queue
    @EventListener(ApplicationReadyEvent.class)
    public void loadQueueOnStartup() {
        List<Appointment> all = appointmentRepository.findAll();
        schedulerQueue.clear();
        schedulerQueue.addAll(all);
        System.out.println("Scheduler queue loaded with "
                + all.size() + " appointments");
    }

    public void addToQueue(Appointment appointment) {
        schedulerQueue.offer(appointment);
    }

    public List<Appointment> getScheduledQueue() {
        List<Appointment> sorted = new ArrayList<>(schedulerQueue);
        sorted.sort(Comparator.comparingInt(Appointment::getPriority));
        return sorted;
    }

    public Appointment processNext() {
        return schedulerQueue.poll();
    }

    public void clearQueue() {
        schedulerQueue.clear();
    }
}