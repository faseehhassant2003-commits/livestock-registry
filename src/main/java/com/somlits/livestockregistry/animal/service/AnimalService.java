package com.somlits.livestockregistry.animal.service;

import com.somlits.livestockregistry.animal.dto.AnimalRequest;
import com.somlits.livestockregistry.animal.entity.Animal;
import com.somlits.livestockregistry.animal.entity.AnimalStatus;
import com.somlits.livestockregistry.animal.entity.Species;
import com.somlits.livestockregistry.animal.repository.AnimalRepository;
import com.somlits.livestockregistry.exception.BusinessRuleViolationException;
import com.somlits.livestockregistry.exception.DuplicateResourceException;
import com.somlits.livestockregistry.exception.ResourceNotFoundException;
import com.somlits.livestockregistry.farmer.entity.Farmer;
import com.somlits.livestockregistry.farmer.repository.FarmerRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AnimalService {

    private final AnimalRepository animalRepository;
    private final FarmerRepository farmerRepository;

    public AnimalService(AnimalRepository animalRepository, FarmerRepository farmerRepository) {
        this.animalRepository = animalRepository;
        this.farmerRepository = farmerRepository;
    }

    @Transactional
    public Animal createAnimal(AnimalRequest request) {
        if (animalRepository.existsByTagNumber(request.getTagNumber())) {
            throw new DuplicateResourceException("Animal tag number already registered");
        }

        Farmer farmer = farmerRepository.findById(request.getFarmerId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Farmer not found with id: " + request.getFarmerId()));

        if (!"ACTIVE".equals(farmer.getStatus())) {
            throw new BusinessRuleViolationException(
                    "Animal can only be registered to an ACTIVE farmer");
        }

        Animal animal = new Animal();
        animal.setTagNumber(request.getTagNumber());
        animal.setSpecies(request.getSpecies());
        animal.setBreed(request.getBreed());
        animal.setGender(request.getGender());
        animal.setDateOfBirth(request.getDateOfBirth());
        animal.setFarmer(farmer);

        return animalRepository.save(animal);
    }

    @Transactional
    public Animal updateAnimalStatus(Long id, AnimalStatus newStatus) {
        Animal animal = animalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Animal not found with id: " + id));

        if (animal.getStatus() == AnimalStatus.DECEASED && newStatus == AnimalStatus.ALIVE) {
            throw new BusinessRuleViolationException(
                    "A DECEASED animal cannot be changed back to ALIVE");
        }

        animal.setStatus(newStatus);
        return animalRepository.save(animal);
    }

    @Transactional
    public Animal transferAnimal(Long animalId, Long targetFarmerId) {
        Animal animal = animalRepository.findById(animalId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Animal not found with id: " + animalId));

        if (animal.getStatus() == AnimalStatus.DECEASED) {
            throw new BusinessRuleViolationException(
                    "A DECEASED animal cannot be transferred");
        }

        Farmer targetFarmer = farmerRepository.findById(targetFarmerId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Farmer not found with id: " + targetFarmerId));

        if (!"ACTIVE".equals(targetFarmer.getStatus())) {
            throw new BusinessRuleViolationException(
                    "Animal can only be transferred to an ACTIVE farmer");
        }

        if (animal.getFarmer().getId().equals(targetFarmerId)) {
            throw new BusinessRuleViolationException(
                    "Animal is already registered to this farmer");
        }

        animal.setFarmer(targetFarmer);
        return animalRepository.save(animal);
    }

    @Transactional(readOnly = true)
    public Animal getAnimalById(Long id) {
        return animalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Animal not found with id: " + id));
    }

    @Transactional(readOnly = true)
    public Page<Animal> getAnimals(
            Pageable pageable,
            Species species,
            AnimalStatus status,
            Long farmerId) {
        return animalRepository.findByFilters(species, status, farmerId, pageable);
    }
}
