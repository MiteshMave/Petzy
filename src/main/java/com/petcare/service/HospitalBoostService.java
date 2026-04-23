package com.petcare.service;

import com.petcare.model.User;
import com.petcare.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class HospitalBoostService {

    @Autowired
    private UserRepository userRepository;

    public void awardCredits(User hospital, int credits, String reason) {
        hospital.setBoostCredits(hospital.getBoostCredits() + credits);
        checkVerifiedStatus(hospital);
        userRepository.save(hospital);
        System.out.println("Awarded " + credits + " boost credits to " + hospital.getName() + " — " + reason);
    }

    private void checkVerifiedStatus(User hospital) {
        // Auto-award verified badge when hospital reaches 300 credits
        if (hospital.getBoostCredits() >= 300 && !hospital.getIsVerified()) {
            hospital.setIsVerified(true);
            System.out.println(hospital.getName() + " is now a Verified Hospital!");
        }
    }

    public String getBoostTier(int credits) {
        if (credits >= 500) return "PLATINUM — Top placement + Verified badge";
        if (credits >= 300) return "GOLD — Featured on homepage + Verified badge";
        if (credits >= 100) return "SILVER — Highlighted in search";
        return "BASIC — Listed in search results";
    }
}