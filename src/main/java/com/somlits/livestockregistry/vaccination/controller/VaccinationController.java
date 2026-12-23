package com.somlits.livestockregistry.vaccination.controller;

import com.somlits.livestockregistry.vaccination.dto.VaccinationRequest;
import com.somlits.livestockregistry.vaccination.dto.VaccinationResponse;
import com.somlits.livestockregistry.vaccination.service.VaccinationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Vaccination APIs", description = "APIs for recording and viewing animal vaccination history")
@RestController
@RequestMapping("/api/v1/animals/{animalId}/vaccinations")
public class VaccinationController {

    private final VaccinationService vaccinationService;

    public VaccinationController(VaccinationService vaccinationService) {
        this.vaccinationService = vaccinationService;
    }

    @Operation(
            summary = "Register a vaccination",
            description = "Records a vaccination for an animal. The animal must exist and must not be deceased."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Vaccination registered successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid vaccination details"),
            @ApiResponse(responseCode = "404", description = "Animal not found"),
            @ApiResponse(responseCode = "422", description = "Vaccination rejected by a business rule, such as a deceased animal or a duplicate vaccine within 30 days")
    })
    @PostMapping
    public ResponseEntity<VaccinationResponse> createVaccination(
            @PathVariable Long animalId,
            @Valid @RequestBody VaccinationRequest request) {
        VaccinationResponse response =
                vaccinationService.createVaccination(animalId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(
            summary = "Get vaccination history",
            description = "Returns the vaccination records for the specified animal, ordered by vaccination date with the newest first."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Vaccination history retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Animal not found")
    })
    @GetMapping
    public ResponseEntity<List<VaccinationResponse>> getVaccinations(
            @PathVariable Long animalId) {
        return ResponseEntity.ok(vaccinationService.getVaccinationsByAnimal(animalId));
    }
}
