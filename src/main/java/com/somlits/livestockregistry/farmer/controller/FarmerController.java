package com.somlits.livestockregistry.farmer.controller;

import com.somlits.livestockregistry.farmer.entity.Farmer;
import com.somlits.livestockregistry.farmer.service.FarmerService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/farmers")
public class FarmerController {

    private final FarmerService farmerService;

    public FarmerController(FarmerService farmerService) {
        this.farmerService = farmerService;
    }

    @PostMapping
    public ResponseEntity<Farmer> createFarmer(@Valid @RequestBody Farmer farmer) {
        Farmer createdFarmer = farmerService.createFarmer(farmer);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdFarmer);
    }

    @GetMapping
    public ResponseEntity<Page<Farmer>> getAllFarmers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {
        return ResponseEntity.ok(farmerService.getAllFarmers(PageRequest.of(page, size)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Farmer> getFarmerById(@PathVariable Long id) {
        return ResponseEntity.ok(farmerService.getFarmerById(id));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<Farmer>> getFarmersByStatus(@PathVariable String status) {
        return ResponseEntity.ok(farmerService.getFarmersByStatus(status));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Farmer> updateFarmer(
            @PathVariable Long id,
            @Valid @RequestBody Farmer farmer) {

        return ResponseEntity.ok(farmerService.updateFarmer(id, farmer));
    }

    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<Farmer> deactivateFarmer(@PathVariable Long id) {
        return ResponseEntity.ok(farmerService.deactivateFarmer(id));
    }

    @PatchMapping("/{id}/activate")
    public ResponseEntity<Farmer> activateFarmer(@PathVariable Long id) {
        return ResponseEntity.ok(farmerService.activateFarmer(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFarmer(@PathVariable Long id) {
        farmerService.deleteFarmer(id);
        return ResponseEntity.noContent().build();
    }
}
