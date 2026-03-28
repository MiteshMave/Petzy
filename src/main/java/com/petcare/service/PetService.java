package com.petcare.service;
import com.petcare.dto.PetRequest;
import com.petcare.model.Pet;
import com.petcare.model.User;
import com.petcare.repository.PetRepository;
import com.petcare.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;
@Service
public class PetService {
    @Autowired
    private PetRepository petRepository;
    @Autowired
    private UserRepository userRepository;

    public String addPet(PetRequest request, String ownerEmail){
       // Find the owner by email
        Optional<User> optionalUser = userRepository.findByEmail(ownerEmail);

        if (optionalUser.isEmpty()) {
            return "Owner not found";
        }

        User owner = optionalUser.get();

        // Create pet object
        Pet pet = new Pet();
        pet.setName(request.getName());
        pet.setSpecies(request.getSpecies());
        pet.setBreed(request.getBreed());
        pet.setAge(request.getAge());
        pet.setWeight(request.getWeight());
        pet.setOwner(owner);

        // Save to database
        petRepository.save(pet);

        return "Pet added successfully";
    }
    public List<Pet> getMyPets(String ownerEmail) {

        Optional<User> optionalUser = userRepository.findByEmail(ownerEmail);

        if (optionalUser.isEmpty()) {
            return List.of();
        }

        return petRepository.findByOwner(optionalUser.get());
    }
}




