package com.petcare.service;
import com.petcare.dto.RegisterRequest;
import com.petcare.model.User;
import com.petcare.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.petcare.dto.LoginRequest;
import java.util.Optional;

@Service
public class UserService {
    @Autowired
    private UserRepository userRepository;

    public String registerUser(RegisterRequest request) {

        // Check if email already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            return "Email already registered";
        }

        // Create new user object
        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(request.getPassword()); // plain text for now, BCrypt on Day 4
        user.setRole(request.getRole());
        user.setPhone(request.getPhone());

        // Save to database
        userRepository.save(user);

        return "User registered successfully";
    }
    // login User logic
    public String loginUser(LoginRequest request) {

        // Step 1: Find user by email
        Optional<User> optionalUser = userRepository.findByEmail(request.getEmail());

        // Step 2: Check if user exists
        if (optionalUser.isEmpty()) {
            return "User not found";
        }

        User user = optionalUser.get();

        // Step 3: Check if password matches
        if (!user.getPassword().equals(request.getPassword())) {
            return "Wrong password";
        }

        // Step 4: Return success
        return "Login successful. Role: " + user.getRole();
    }

}


