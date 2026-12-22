package com.somlits.livestockregistry.farmer.controller;

import com.somlits.livestockregistry.farmer.dto.FarmerRequest;
import com.somlits.livestockregistry.farmer.dto.FarmerResponse;
import com.somlits.livestockregistry.farmer.dto.FarmerStatusRequest;
import com.somlits.livestockregistry.farmer.entity.Farmer;
import com.somlits.livestockregistry.farmer.entity.FarmerStatus;
import com.somlits.livestockregistry.farmer.service.FarmerService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/farmers")
public class FarmerController {

    private final FarmerService farmerService;

    public FarmerController(FarmerService farmerService) {
        this.farmerService = farmerService;
    }

    @PostMapping
    public ResponseEntity<FarmerResponse> createFarmer(@Valid @RequestBody FarmerRequest request) {
        Farmer createdFarmer = farmerService.createFarmer(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(new FarmerResponse(createdFarmer));
    }

    @GetMapping
    public ResponseEntity<Page<FarmerResponse>> getAllFarmers(
            @RequestParam(defaultValue = "0") @Min(value = 0, message = "Page must be 0 or greater") int page,
            @RequestParam(defaultValue = "5") @Min(value = 1, message = "Size must be at least 1") int size,
            @RequestParam(required = false) FarmerStatus status) {
        Page<FarmerResponse> response = farmerService
                .getFarmers(PageRequest.of(page, size), status)
                .map(FarmerResponse::new);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FarmerResponse> getFarmerById(@PathVariable Long id) {
        Farmer farmer = farmerService.getFarmerById(id);
        return ResponseEntity.ok(new FarmerResponse(farmer));
    }

    @PutMapping("/{id}")
    public ResponseEntity<FarmerResponse> updateFarmer(
            @PathVariable Long id,
            @Valid @RequestBody FarmerRequest request) {

        Farmer updatedFarmer = farmerService.updateFarmer(id, request);
        return ResponseEntity.ok(new FarmerResponse(updatedFarmer));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<FarmerResponse> updateFarmerStatus(
            @PathVariable Long id,
            @Valid @RequestBody FarmerStatusRequest request) {
        Farmer farmer = farmerService.updateFarmerStatus(id, request.getStatus());
        return ResponseEntity.ok(new FarmerResponse(farmer));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFarmer(@PathVariable Long id) {
        farmerService.deleteFarmer(id);
        return ResponseEntity.noContent().build();
    }
}
