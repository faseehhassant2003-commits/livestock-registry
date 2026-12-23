package com.somlits.livestockregistry.vaccination.controller;

import com.somlits.livestockregistry.vaccination.dto.VaccinationResponse;
import com.somlits.livestockregistry.vaccination.service.VaccinationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "Vaccination APIs", description = "APIs for recording and viewing animal vaccinations")
@RestController
@RequestMapping("/api/v1/vaccinations")
public class DueVaccinationController {

    private final VaccinationService vaccinationService;

    public DueVaccinationController(VaccinationService vaccinationService) {
        this.vaccinationService = vaccinationService;
    }

    @Operation(
            summary = "Get due vaccinations",
            description = "Returns vaccination records whose next due date is today or earlier, ordered by due date."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Due vaccinations retrieved successfully")
    })
    @GetMapping("/due")
    public ResponseEntity<List<VaccinationResponse>> getDueVaccinations() {
        return ResponseEntity.ok(vaccinationService.getDueVaccinations());
    }
}
