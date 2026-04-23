package com.petcare.service;

import com.petcare.model.PawTier;
import com.petcare.model.User;
import com.petcare.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class PawPointsService {

    @Autowired
    private UserRepository userRepository;

    public void awardPoints(User user, int points, String reason) {
        user.setPawPoints(user.getPawPoints() + points);
        user.setTotalLifetimePoints(user.getTotalLifetimePoints() + points);
        user.setPawTier(calculateTier(user.getTotalLifetimePoints()));
        userRepository.save(user);
        System.out.println("Awarded " + points + " PawPoints to " + user.getName() + " — " + reason);
    }

    public void deductPoints(User user, int points) {
        int current = user.getPawPoints();
        user.setPawPoints(Math.max(0, current - points));
        userRepository.save(user);
    }

    private PawTier calculateTier(int lifetimePoints) {
        if (lifetimePoints >= 3000) return PawTier.CHAMPION_PAW;
        if (lifetimePoints >= 1500) return PawTier.PLATINUM_PAW;
        if (lifetimePoints >= 600)  return PawTier.GOLD_PAW;
        if (lifetimePoints >= 200)  return PawTier.SILVER_PAW;
        return PawTier.NEW_PAW;
    }
}