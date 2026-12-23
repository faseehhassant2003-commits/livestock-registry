package com.somlits.livestockregistry.animal.controller;

import com.somlits.livestockregistry.animal.dto.AnimalRequest;
import com.somlits.livestockregistry.animal.dto.AnimalResponse;
import com.somlits.livestockregistry.animal.dto.AnimalStatusRequest;
import com.somlits.livestockregistry.animal.dto.AnimalTransferRequest;
import com.somlits.livestockregistry.animal.entity.AnimalStatus;
import com.somlits.livestockregistry.animal.entity.Species;
import com.somlits.livestockregistry.animal.service.AnimalService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Animal APIs", description = "APIs for registering and managing animals")
@RestController
@RequestMapping("/api/v1/animals")
public class AnimalController {

    private final AnimalService animalService;

    public AnimalController(AnimalService animalService) {
        this.animalService = animalService;
    }

    @Operation(summary = "Register an animal", description = "Registers a new animal under an existing active farmer.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Animal successfully registered"),
            @ApiResponse(responseCode = "400", description = "Invalid animal details"),
            @ApiResponse(responseCode = "404", description = "Farmer not found"),
            @ApiResponse(responseCode = "409", description = "Animal tag number already exists"),
            @ApiResponse(responseCode = "422", description = "Animal cannot be registered under an inactive farmer")
    })
    @PostMapping
    public ResponseEntity<AnimalResponse> createAnimal(@Valid @RequestBody AnimalRequest request) {
        AnimalResponse createdAnimal = animalService.createAnimal(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdAnimal);
    }

    @Operation(summary = "Get all animals", description = "Returns a paginated list of animals. Results can be filtered by species, status, and farmer ID.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Animals successfully retrieved"),
            @ApiResponse(responseCode = "400", description = "Invalid pagination or filter parameters")
    })
    @GetMapping
    public ResponseEntity<Page<AnimalResponse>> getAllAnimals(
            @RequestParam(defaultValue = "0") @Min(value = 0, message = "Page must be 0 or greater") int page,
            @RequestParam(defaultValue = "5") @Min(value = 1, message = "Size must be at least 1") int size,
            @RequestParam(required = false) Species species,
            @RequestParam(required = false) AnimalStatus status,
            @RequestParam(required = false) Long farmerId) {

        Page<AnimalResponse> response = animalService
                .getAnimals(PageRequest.of(page, size), species, status, farmerId);

        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Get animal by ID", description = "Retrieves a single animal using its ID.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Animal successfully retrieved"),
            @ApiResponse(responseCode = "404", description = "Animal not found")
    })
    @GetMapping("/{id}")
    public ResponseEntity<AnimalResponse> getAnimalById(@PathVariable Long id) {
        return ResponseEntity.ok(animalService.getAnimalById(id));
    }

    @Operation(summary = "Update animal status", description = "Changes an animal's status, subject to the animal status business rules.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Animal status successfully updated"),
            @ApiResponse(responseCode = "400", description = "Invalid status request"),
            @ApiResponse(responseCode = "404", description = "Animal not found"),
            @ApiResponse(responseCode = "422", description = "The requested status change violates a business rule")
    })
    @PatchMapping("/{id}/status")
    public ResponseEntity<AnimalResponse> updateAnimalStatus(
            @PathVariable Long id,
            @Valid @RequestBody AnimalStatusRequest request) {

        AnimalResponse updatedAnimal = animalService.updateAnimalStatus(id, request.getStatus());
        return ResponseEntity.ok(updatedAnimal);
    }

    @Operation(summary = "Transfer an animal", description = "Transfers an animal to another existing active farmer.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Animal successfully transferred"),
            @ApiResponse(responseCode = "400", description = "Invalid transfer request"),
            @ApiResponse(responseCode = "404", description = "Animal or target farmer not found"),
            @ApiResponse(responseCode = "422", description = "Transfer is not allowed by the business rules")
    })
    @PostMapping("/{id}/transfer")
    public ResponseEntity<AnimalResponse> transferAnimal(
            @PathVariable Long id,
            @Valid @RequestBody AnimalTransferRequest request) {

        AnimalResponse transferredAnimal =
                animalService.transferAnimal(id, request.getTargetFarmerId());
        return ResponseEntity.ok(transferredAnimal);
    }
}
