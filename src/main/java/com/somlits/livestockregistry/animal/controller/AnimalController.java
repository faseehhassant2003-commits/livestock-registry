package com.somlits.livestockregistry.animal.controller;

import com.somlits.livestockregistry.animal.dto.AnimalRequest;
import com.somlits.livestockregistry.animal.dto.AnimalResponse;
import com.somlits.livestockregistry.animal.entity.Animal;
import com.somlits.livestockregistry.animal.service.AnimalService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/animals")
public class AnimalController {

    private final AnimalService animalService;

    public AnimalController(AnimalService animalService) {
        this.animalService = animalService;
    }

    @PostMapping
    public ResponseEntity<AnimalResponse> createAnimal(@Valid @RequestBody AnimalRequest request) {
        Animal createdAnimal = animalService.createAnimal(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(new AnimalResponse(createdAnimal));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AnimalResponse> getAnimalById(@PathVariable Long id) {
        Animal animal = animalService.getAnimalById(id);
        return ResponseEntity.ok(new AnimalResponse(animal));
    }
}
