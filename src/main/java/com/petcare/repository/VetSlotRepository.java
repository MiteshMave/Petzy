package com.petcare.repository;

import com.petcare.model.User;
import com.petcare.model.VetSlot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface VetSlotRepository extends JpaRepository<VetSlot, Long> {

    List<VetSlot> findByProviderAndSlotDate(
            User provider, LocalDate date);

    List<VetSlot> findByProviderAndSlotDateAndIsBooked(
            User provider, LocalDate date, Boolean isBooked);

    Optional<VetSlot> findByProviderAndSlotDateAndSlotTime(
            User provider, LocalDate date, LocalTime time);

    List<VetSlot> findByProvider(User provider);
}