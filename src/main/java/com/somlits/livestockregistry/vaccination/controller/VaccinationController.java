package com.somlits.livestockregistry.vaccination.controller;

import com.somlits.livestockregistry.vaccination.dto.VaccinationRequest;
import com.somlits.livestockregistry.vaccination.dto.VaccinationResponse;
import com.somlits.livestockregistry.vaccination.service.VaccinationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/animals/{animalId}/vaccinations")
public class VaccinationController {

    private final VaccinationService vaccinationService;

    public VaccinationController(VaccinationService vaccinationService) {
        this.vaccinationService = vaccinationService;
    }

    @PostMapping
    public ResponseEntity<VaccinationResponse> createVaccination(
            @PathVariable Long animalId,
            @Valid @RequestBody VaccinationRequest request) {
        VaccinationResponse response =
                vaccinationService.createVaccination(animalId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<VaccinationResponse>> getVaccinations(
            @PathVariable Long animalId) {
        return ResponseEntity.ok(vaccinationService.getVaccinationsByAnimal(animalId));
    }
}
