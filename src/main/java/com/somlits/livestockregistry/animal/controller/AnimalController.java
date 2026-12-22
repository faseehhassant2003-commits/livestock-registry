package com.somlits.livestockregistry.animal.controller;

import com.somlits.livestockregistry.animal.dto.AnimalRequest;
import com.somlits.livestockregistry.animal.dto.AnimalResponse;
import com.somlits.livestockregistry.animal.dto.AnimalStatusRequest;
import com.somlits.livestockregistry.animal.dto.AnimalTransferRequest;
import com.somlits.livestockregistry.animal.entity.Animal;
import com.somlits.livestockregistry.animal.entity.AnimalStatus;
import com.somlits.livestockregistry.animal.entity.Species;
import com.somlits.livestockregistry.animal.service.AnimalService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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

    @GetMapping
    public ResponseEntity<Page<AnimalResponse>> getAllAnimals(
            @RequestParam(defaultValue = "0") @Min(value = 0, message = "Page must be 0 or greater") int page,
            @RequestParam(defaultValue = "5") @Min(value = 1, message = "Size must be at least 1") int size,
            @RequestParam(required = false) Species species,
            @RequestParam(required = false) AnimalStatus status,
            @RequestParam(required = false) Long farmerId) {

        Page<AnimalResponse> response = animalService
                .getAnimals(PageRequest.of(page, size), species, status, farmerId)
                .map(AnimalResponse::new);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AnimalResponse> getAnimalById(@PathVariable Long id) {
        Animal animal = animalService.getAnimalById(id);
        return ResponseEntity.ok(new AnimalResponse(animal));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<AnimalResponse> updateAnimalStatus(
            @PathVariable Long id,
            @Valid @RequestBody AnimalStatusRequest request) {

        Animal updatedAnimal = animalService.updateAnimalStatus(id, request.getStatus());
        return ResponseEntity.ok(new AnimalResponse(updatedAnimal));
    }

    @PostMapping("/{id}/transfer")
    public ResponseEntity<AnimalResponse> transferAnimal(
            @PathVariable Long id,
            @Valid @RequestBody AnimalTransferRequest request) {

        Animal transferredAnimal = animalService.transferAnimal(id, request.getTargetFarmerId());
        return ResponseEntity.ok(new AnimalResponse(transferredAnimal));
    }
}
