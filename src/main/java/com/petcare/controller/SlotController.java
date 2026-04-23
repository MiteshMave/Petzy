package com.petcare.controller;

import com.petcare.model.*;
import com.petcare.repository.UserRepository;
import com.petcare.repository.VetSlotRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;

@RestController
@RequestMapping("/api/slots")
public class SlotController {

    @Autowired private VetSlotRepository vetSlotRepository;
    @Autowired private UserRepository userRepository;

    // ── Vet adds a single slot ──────────────────────────────────
    @PostMapping("/add")
    public ResponseEntity<String> addSlot(
            @RequestParam String email,
            @RequestParam String date,
            @RequestParam String time) {

        Optional<User> opt = userRepository.findByEmail(email);
        if (opt.isEmpty()) return ResponseEntity.ok("Provider not found");
        User provider = opt.get();

        LocalDate d = LocalDate.parse(date);
        LocalTime t = LocalTime.parse(time);

        // Duplicate prevention
        Optional<VetSlot> existing =
                vetSlotRepository.findByProviderAndSlotDateAndSlotTime(
                        provider, d, t);
        if (existing.isPresent())
            return ResponseEntity.ok("Slot already exists for this time");

        VetSlot slot = new VetSlot();
        slot.setProvider(provider);
        slot.setSlotDate(d);
        slot.setSlotTime(t);
        slot.setIsBooked(false);
        slot.setProviderType(
                provider.getRole() == Role.VET
                        ? ProviderType.VET : ProviderType.HOSPITAL);

        vetSlotRepository.save(slot);
        return ResponseEntity.ok("Slot added successfully");
    }

    // ── Vet adds multiple predefined slots at once ──────────────
    @PostMapping("/add-bulk")
    public ResponseEntity<String> addBulk(
            @RequestParam String email,
            @RequestParam String date,
            @RequestBody List<String> times) {

        Optional<User> opt = userRepository.findByEmail(email);
        if (opt.isEmpty()) return ResponseEntity.ok("Provider not found");
        User provider = opt.get();
        LocalDate d = LocalDate.parse(date);
        int added = 0;

        for (String time : times) {
            LocalTime t = LocalTime.parse(time);
            Optional<VetSlot> ex =
                    vetSlotRepository.findByProviderAndSlotDateAndSlotTime(
                            provider, d, t);
            if (ex.isPresent()) continue;

            VetSlot slot = new VetSlot();
            slot.setProvider(provider);
            slot.setSlotDate(d);
            slot.setSlotTime(t);
            slot.setIsBooked(false);
            slot.setProviderType(
                    provider.getRole() == Role.VET
                            ? ProviderType.VET : ProviderType.HOSPITAL);
            vetSlotRepository.save(slot);
            added++;
        }
        return ResponseEntity.ok(added + " slots added successfully");
    }

    // ── Vet removes a slot ──────────────────────────────────────
    @DeleteMapping("/remove/{slotId}")
    public ResponseEntity<String> removeSlot(@PathVariable Long slotId) {
        Optional<VetSlot> slot = vetSlotRepository.findById(slotId);
        if (slot.isEmpty()) return ResponseEntity.ok("Slot not found");
        if (Boolean.TRUE.equals(slot.get().getIsBooked()))
            return ResponseEntity.ok("Cannot remove a booked slot");
        vetSlotRepository.deleteById(slotId);
        return ResponseEntity.ok("Slot removed");
    }

    // ── Get ALL slots for vet (for vet dashboard management) ────
    @GetMapping("/my-slots")
    public ResponseEntity<List<Map<String, Object>>> getMySlots(
            @RequestParam String email,
            @RequestParam String date) {

        Optional<User> opt = userRepository.findByEmail(email);
        if (opt.isEmpty()) return ResponseEntity.ok(List.of());

        List<VetSlot> slots =
                vetSlotRepository.findByProviderAndSlotDate(
                        opt.get(), LocalDate.parse(date));

        slots.sort(Comparator.comparing(VetSlot::getSlotTime));

        List<Map<String, Object>> result = new ArrayList<>();
        for (VetSlot s : slots) {
            Map<String, Object> m = new HashMap<>();
            m.put("id",       s.getId());
            m.put("time",     s.getSlotTime().toString());
            m.put("isBooked", s.getIsBooked());
            result.add(m);
        }
        return ResponseEntity.ok(result);
    }

    // ── Get FREE slots for patient booking (grouped) ────────────
    @GetMapping("/available")
    public ResponseEntity<Map<String, Object>> getAvailable(
            @RequestParam Long providerId,
            @RequestParam String date) {

        Optional<User> opt = userRepository.findById(providerId);
        if (opt.isEmpty()) {
            return ResponseEntity.ok(Map.of(
                    "available", false,
                    "reason", "Provider not found"));
        }

        User provider = opt.get();

        // Check availability toggle
        if (!Boolean.TRUE.equals(provider.getIsAvailable())) {
            return ResponseEntity.ok(Map.of(
                    "available", false,
                    "reason", "This provider is currently unavailable"));
        }

        // Check verification
        if (!Boolean.TRUE.equals(provider.getIsApproved())) {
            return ResponseEntity.ok(Map.of(
                    "available", false,
                    "reason", "This provider is pending verification"));
        }

        List<VetSlot> freeSlots =
                vetSlotRepository.findByProviderAndSlotDateAndIsBooked(
                        provider, LocalDate.parse(date), false);

        if (freeSlots.isEmpty()) {
            return ResponseEntity.ok(Map.of(
                    "available", true,
                    "slotsExist", false,
                    "reason", "No slots available for this date",
                    "morning",   List.of(),
                    "afternoon", List.of(),
                    "evening",   List.of(),
                    "overnight", List.of()));
        }

        freeSlots.sort(Comparator.comparing(VetSlot::getSlotTime));

        List<Map<String,Object>> morning   = new ArrayList<>();
        List<Map<String,Object>> afternoon = new ArrayList<>();
        List<Map<String,Object>> evening   = new ArrayList<>();
        List<Map<String,Object>> overnight = new ArrayList<>();

        for (VetSlot s : freeSlots) {
            Map<String,Object> m = new HashMap<>();
            m.put("id",   s.getId());
            m.put("time", s.getSlotTime().toString());
            int hour = s.getSlotTime().getHour();
            if      (hour >= 6  && hour < 12) morning.add(m);
            else if (hour >= 12 && hour < 17) afternoon.add(m);
            else if (hour >= 17 && hour < 21) evening.add(m);
            else                              overnight.add(m);
        }

        return ResponseEntity.ok(Map.of(
                "available",  true,
                "slotsExist", true,
                "morning",    morning,
                "afternoon",  afternoon,
                "evening",    evening,
                "overnight",  overnight));
    }

    // ── Mark slot as booked (called from AppointmentService) ────
    @PutMapping("/book/{slotId}")
    public ResponseEntity<String> bookSlot(@PathVariable Long slotId) {
        Optional<VetSlot> slot = vetSlotRepository.findById(slotId);
        if (slot.isEmpty()) return ResponseEntity.ok("Slot not found");
        slot.get().setIsBooked(true);
        vetSlotRepository.save(slot.get());
        return ResponseEntity.ok("Slot booked");
    }

    // ── Toggle vet/hospital availability ────────────────────────
    @PutMapping("/toggle-availability")
    public ResponseEntity<String> toggle(@RequestParam String email) {
        Optional<User> opt = userRepository.findByEmail(email);
        if (opt.isEmpty()) return ResponseEntity.ok("Not found");
        User u = opt.get();
        u.setIsAvailable(!Boolean.TRUE.equals(u.getIsAvailable()));
        userRepository.save(u);
        return ResponseEntity.ok(
                Boolean.TRUE.equals(u.getIsAvailable())
                        ? "Available" : "Unavailable");
    }

    // ── All vets with availability ───────────────────────────────
    @GetMapping("/vets")
    public ResponseEntity<List<Map<String,Object>>> getAllVets() {
        List<User> vets = userRepository.findByRole(Role.VET);
        List<Map<String,Object>> result = new ArrayList<>();
        for (User v : vets) {
            Map<String,Object> m = new HashMap<>();
            m.put("id",             v.getId());
            m.put("name",           v.getName());
            m.put("specialization", v.getSpecialization());
            m.put("isAvailable",
                    Boolean.TRUE.equals(v.getIsAvailable()));
            m.put("isApproved",
                    Boolean.TRUE.equals(v.getIsApproved()));
            result.add(m);
        }
        return ResponseEntity.ok(result);
    }

    // ── All hospitals with availability ─────────────────────────
    @GetMapping("/hospitals")
    public ResponseEntity<List<Map<String,Object>>> getAllHospitals() {
        List<User> hospitals = userRepository.findByRole(Role.HOSPITAL);
        List<Map<String,Object>> result = new ArrayList<>();
        for (User h : hospitals) {
            Map<String,Object> m = new HashMap<>();
            m.put("id",              h.getId());
            m.put("name",            h.getName());
            m.put("hospitalAddress", h.getHospitalAddress());
            m.put("isVerified",
                    Boolean.TRUE.equals(h.getIsVerified()));
            m.put("isAvailable",
                    Boolean.TRUE.equals(h.getIsAvailable()));
            m.put("isApproved",
                    Boolean.TRUE.equals(h.getIsApproved()));
            result.add(m);
        }
        return ResponseEntity.ok(result);
    }

    // ── Super Admin: get pending approvals ──────────────────────
    @GetMapping("/pending")
    public ResponseEntity<List<Map<String,Object>>> getPending() {
        List<User> all = userRepository.findAll();
        List<Map<String,Object>> pending = new ArrayList<>();
        for (User u : all) {
            if ((u.getRole() == Role.VET ||
                    u.getRole() == Role.HOSPITAL) &&
                    !Boolean.TRUE.equals(u.getIsApproved())) {
                Map<String,Object> m = new HashMap<>();
                m.put("id",                 u.getId());
                m.put("name",               u.getName());
                m.put("email",              u.getEmail());
                m.put("role",               u.getRole());
                m.put("registrationNumber", u.getRegistrationNumber());
                pending.add(m);
            }
        }
        return ResponseEntity.ok(pending);
    }

    // ── Super Admin: approve provider ───────────────────────────
    @PutMapping("/approve/{userId}")
    public ResponseEntity<String> approve(@PathVariable Long userId) {
        Optional<User> opt = userRepository.findById(userId);
        if (opt.isEmpty()) return ResponseEntity.ok("Not found");
        opt.get().setIsApproved(true);
        userRepository.save(opt.get());
        return ResponseEntity.ok("Provider approved successfully");
    }

    // ── Vet/Hospital submits profile for review ──────────────────
    @PutMapping("/submit-profile")
    public ResponseEntity<String> submitProfile(
            @RequestParam String email,
            @RequestParam String registrationNumber) {
        Optional<User> opt = userRepository.findByEmail(email);
        if (opt.isEmpty()) return ResponseEntity.ok("Not found");
        User u = opt.get();
        // Only update reg number if it's a real value
        if (!registrationNumber.equals("FROM_REGISTRATION") &&
                !registrationNumber.isBlank()) {
            u.setRegistrationNumber(registrationNumber);
        }
        // Use existing hospitalRegNumber for hospitals if no reg set
        if ((u.getRegistrationNumber() == null ||
                u.getRegistrationNumber().isBlank()) &&
                u.getHospitalRegNumber() != null) {
            u.setRegistrationNumber(u.getHospitalRegNumber());
        }
        userRepository.save(u);
        return ResponseEntity.ok("Submitted for review");
    }
}