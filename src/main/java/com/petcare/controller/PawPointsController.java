package com.petcare.controller;

import com.petcare.model.User;
import com.petcare.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/pawpoints")
public class PawPointsController {

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/my-points")
    public ResponseEntity<Map<String, Object>> getMyPoints(@RequestParam String email) {
        Optional<User> user = userRepository.findByEmail(email);
        if (user.isEmpty()) return ResponseEntity.notFound().build();
        User u = user.get();
        Map<String, Object> data = new HashMap<>();
        data.put("pawPoints", u.getPawPoints());
        data.put("totalLifetimePoints", u.getTotalLifetimePoints());
        data.put("tier", u.getPawTier());
        data.put("nextTierPoints", getNextTierPoints(u.getTotalLifetimePoints()));
        return ResponseEntity.ok(data);
    }

    private int getNextTierPoints(int current) {
        if (current < 200)  return 200 - current;
        if (current < 600)  return 600 - current;
        if (current < 1500) return 1500 - current;
        if (current < 3000) return 3000 - current;
        return 0;
    }
}