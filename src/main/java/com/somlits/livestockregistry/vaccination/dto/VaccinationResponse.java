package com.somlits.livestockregistry.vaccination.dto;

import com.somlits.livestockregistry.vaccination.entity.Vaccination;

import java.time.LocalDate;

public class VaccinationResponse {

    private Long id;
    private String vaccineName;
    private LocalDate vaccinationDate;
    private LocalDate nextDueDate;
    private String administeredBy;
    private Long animalId;

    public VaccinationResponse(Vaccination vaccination) {
        this.id = vaccination.getId();
        this.vaccineName = vaccination.getVaccineName();
        this.vaccinationDate = vaccination.getVaccinationDate();
        this.nextDueDate = vaccination.getNextDueDate();
        this.administeredBy = vaccination.getAdministeredBy();
        this.animalId = vaccination.getAnimal().getId();
    }

    public Long getId() {
        return id;
    }

    public String getVaccineName() {
        return vaccineName;
    }

    public LocalDate getVaccinationDate() {
        return vaccinationDate;
    }

    public LocalDate getNextDueDate() {
        return nextDueDate;
    }

    public String getAdministeredBy() {
        return administeredBy;
    }

    public Long getAnimalId() {
        return animalId;
    }
}
