package com.somlits.livestockregistry.animal.dto;

import com.somlits.livestockregistry.animal.entity.Gender;
import com.somlits.livestockregistry.animal.entity.Species;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public class AnimalRequest {

    @NotNull(message = "Animal tag number is required")
    @Pattern(
            regexp = "^[0-9]{12}$",
            message = "Tag number must contain exactly 12 digits"
    )
    private String tagNumber;

    @NotNull(message = "Species is required")
    private Species species;

    @Size(max = 50, message = "Breed must not exceed 50 characters")
    private String breed;

    @NotNull(message = "Gender is required")
    private Gender gender;

    @NotNull(message = "Date of birth is required")
    @PastOrPresent(message = "Date of birth cannot be in the future")
    private LocalDate dateOfBirth;

    @NotNull(message = "Farmer ID is required")
    private Long farmerId;

    public AnimalRequest() {
    }

    public String getTagNumber() {
        return tagNumber;
    }

    public void setTagNumber(String tagNumber) {
        this.tagNumber = tagNumber;
    }

    public Species getSpecies() {
        return species;
    }

    public void setSpecies(Species species) {
        this.species = species;
    }

    public String getBreed() {
        return breed;
    }

    public void setBreed(String breed) {
        this.breed = breed;
    }

    public Gender getGender() {
        return gender;
    }

    public void setGender(Gender gender) {
        this.gender = gender;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public Long getFarmerId() {
        return farmerId;
    }

    public void setFarmerId(Long farmerId) {
        this.farmerId = farmerId;
    }
}
