package com.somlits.livestockregistry.farmer.controller;

import com.somlits.livestockregistry.farmer.dto.FarmerRequest;
import com.somlits.livestockregistry.farmer.dto.FarmerResponse;
import com.somlits.livestockregistry.farmer.dto.FarmerSummaryResponse;
import com.somlits.livestockregistry.farmer.dto.FarmerStatusRequest;
import com.somlits.livestockregistry.farmer.entity.FarmerStatus;
import com.somlits.livestockregistry.farmer.service.FarmerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Farmer APIs", description = "APIs for registering and managing farmers")
@RestController
@RequestMapping("/api/v1/farmers")
public class FarmerController {

    private final FarmerService farmerService;

    public FarmerController(FarmerService farmerService) {
        this.farmerService = farmerService;
    }

    @Operation(summary = "Register a farmer", description = "Creates a new farmer in the livestock registry.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Farmer successfully created"),
            @ApiResponse(responseCode = "400", description = "Invalid farmer details"),
            @ApiResponse(responseCode = "409", description = "A farmer with this mobile number already exists")
    })
    @PostMapping
    public ResponseEntity<FarmerResponse> createFarmer(@Valid @RequestBody FarmerRequest request) {
        FarmerResponse response = farmerService.createFarmer(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "Get all farmers", description = "Returns a paginated list of farmers. You can optionally filter the results by farmer status.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Farmers retrieved successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid pagination parameters or farmer status")
    })
    @GetMapping
    public ResponseEntity<Page<FarmerResponse>> getAllFarmers(
            @RequestParam(defaultValue = "0") @Min(value = 0, message = "Page must be 0 or greater") int page,
            @RequestParam(defaultValue = "5") @Min(value = 1, message = "Size must be at least 1") int size,
            @RequestParam(required = false) FarmerStatus status) {
        Page<FarmerResponse> response = farmerService
                .getFarmers(PageRequest.of(page, size), status);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Get farmer by ID", description = "Retrieves the details of a single farmer using the farmer ID.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Farmer retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Farmer not found")
    })
    @GetMapping("/{id}")
    public ResponseEntity<FarmerResponse> getFarmerById(@PathVariable Long id) {
        FarmerResponse response = farmerService.getFarmerById(id);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Get farmer summary", description = "Returns the farmer's total, alive, and deceased animal counts.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Farmer summary retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Farmer not found")
    })
    @GetMapping("/{farmerId}/summary")
    public ResponseEntity<FarmerSummaryResponse> getFarmerSummary(@PathVariable Long farmerId) {
        FarmerSummaryResponse response = farmerService.getFarmerSummary(farmerId);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Update farmer", description = "Updates the details of an existing farmer using the farmer ID.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Farmer updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid farmer details"),
            @ApiResponse(responseCode = "404", description = "Farmer not found"),
            @ApiResponse(responseCode = "409", description = "A farmer with this mobile number already exists")
    })
    @PutMapping("/{id}")
    public ResponseEntity<FarmerResponse> updateFarmer(
            @PathVariable Long id,
            @Valid @RequestBody FarmerRequest request) {

        FarmerResponse response = farmerService.updateFarmer(id, request);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Update farmer status", description = "Changes the status of an existing farmer to ACTIVE or INACTIVE.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Farmer status updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid farmer status"),
            @ApiResponse(responseCode = "404", description = "Farmer not found"),
            @ApiResponse(responseCode = "422", description = "Farmer cannot be deactivated while owning alive animals")
    })
    @PatchMapping("/{id}/status")
    public ResponseEntity<FarmerResponse> updateFarmerStatus(
            @PathVariable Long id,
            @Valid @RequestBody FarmerStatusRequest request) {
        FarmerResponse response = farmerService.updateFarmerStatus(id, request.getStatus());
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Delete farmer", description = "Deletes an existing farmer using the farmer ID, when deletion is allowed by the business rules.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Farmer deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Farmer not found"),
            @ApiResponse(responseCode = "422", description = "Farmer cannot be deleted because of business rules")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFarmer(@PathVariable Long id) {
        farmerService.deleteFarmer(id);
        return ResponseEntity.noContent().build();
    }
}
