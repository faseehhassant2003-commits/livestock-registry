package com.somlits.livestockregistry.animal.dto;

import com.somlits.livestockregistry.animal.entity.Animal;
import com.somlits.livestockregistry.animal.entity.AnimalStatus;
import com.somlits.livestockregistry.animal.entity.Gender;
import com.somlits.livestockregistry.animal.entity.Species;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class AnimalResponse {

    private Long id;
    private String tagNumber;
    private Species species;
    private String breed;
    private Gender gender;
    private LocalDate dateOfBirth;
    private AnimalStatus status;
    private Long farmerId;
    private LocalDateTime createdAt;

    public AnimalResponse(Animal animal) {
        this.id = animal.getId();
        this.tagNumber = animal.getTagNumber();
        this.species = animal.getSpecies();
        this.breed = animal.getBreed();
        this.gender = animal.getGender();
        this.dateOfBirth = animal.getDateOfBirth();
        this.status = animal.getStatus();
        this.farmerId = animal.getFarmer().getId();
        this.createdAt = animal.getCreatedAt();
    }

    public Long getId() { return id; }
    public String getTagNumber() { return tagNumber; }
    public Species getSpecies() { return species; }
    public String getBreed() { return breed; }
    public Gender getGender() { return gender; }
    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public AnimalStatus getStatus() { return status; }
    public Long getFarmerId() { return farmerId; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
