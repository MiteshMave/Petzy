package com.petcare.service;

import com.petcare.dto.LoginRequest;
import com.petcare.dto.RegisterRequest;
import com.petcare.model.PawTier;
import com.petcare.model.Role;
import com.petcare.model.User;
import com.petcare.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.Optional;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    public String registerUser(RegisterRequest request) {

        if (userRepository.existsByEmail(request.getEmail())) {
            return "Email already registered";
        }

        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(request.getPassword());
        user.setRole(request.getRole());
        user.setPhone(request.getPhone());

        // VET specific fields
        if (request.getRole() == Role.VET) {
            user.setSpecialization(request.getSpecialization());
            user.setClinicName(request.getClinicName());
            user.setClinicAddress(request.getClinicAddress());
        }

        // HOSPITAL specific fields
        if (request.getRole() == Role.HOSPITAL) {
            user.setHospitalAddress(request.getHospitalAddress());
            user.setHospitalRegNumber(request.getHospitalRegNumber());
            user.setBoostCredits(100);
        }

        // PawPoints welcome bonus for PET_OWNER and VET
        if (request.getRole() == Role.PET_OWNER || request.getRole() == Role.VET) {
            user.setPawPoints(100);
            user.setTotalLifetimePoints(100);
            user.setPawTier(PawTier.NEW_PAW);
        }

        userRepository.save(user);
        return "Registered successfully";
    }

    public String loginUser(LoginRequest request) {
        Optional<User> userOpt =
                userRepository.findByEmail(request.getEmail());

        if (userOpt.isEmpty())
            return "User not found";

        User user = userOpt.get();

        // Block disabled accounts
        if (Boolean.FALSE.equals(user.getIsActive())) {
            return "Your account has been disabled. " +
                    "Please contact support.";
        }

        if (!user.getPassword().equals(request.getPassword()))
            return "Invalid password";

        return "Login successful. Role: " + user.getRole();
    }
}