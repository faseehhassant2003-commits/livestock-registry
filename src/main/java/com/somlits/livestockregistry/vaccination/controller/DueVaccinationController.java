package com.somlits.livestockregistry.vaccination.controller;

import com.somlits.livestockregistry.vaccination.dto.VaccinationResponse;
import com.somlits.livestockregistry.vaccination.service.VaccinationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import jakarta.validation.constraints.Min;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "Vaccination APIs", description = "APIs for recording and viewing animal vaccinations")
@Validated
@RestController
@RequestMapping("/api/v1/vaccinations")
public class DueVaccinationController {

    private final VaccinationService vaccinationService;

    public DueVaccinationController(VaccinationService vaccinationService) {
        this.vaccinationService = vaccinationService;
    }

    @Operation(
            summary = "Get due vaccinations",
            description = "Returns vaccinations due within the next N days for ALIVE animals, ordered by due date."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Due vaccinations retrieved successfully")
    })
    @GetMapping("/due")
    public ResponseEntity<List<VaccinationResponse>> getDueVaccinations(@RequestParam(defaultValue = "7") @Min(0) int withinDays) {
        return ResponseEntity.ok(vaccinationService.getDueVaccinations(withinDays));
    }
}

