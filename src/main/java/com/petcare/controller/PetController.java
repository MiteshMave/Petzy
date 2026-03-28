package com.petcare.controller;

import com.petcare.dto.PetRequest;
import com.petcare.model.Pet;
import com.petcare.service.PetService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/pets")
public class PetController {

    @Autowired
    private PetService petService;

    @PostMapping("/add")
    public ResponseEntity<String> addPet(
            @RequestBody PetRequest request,
            @RequestParam String email) {

        String result = petService.addPet(request, email);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/my")
    public ResponseEntity<List<Pet>> getMyPets(@RequestParam String email) {
        List<Pet> pets = petService.getMyPets(email);
        return ResponseEntity.ok(pets);
    }
}