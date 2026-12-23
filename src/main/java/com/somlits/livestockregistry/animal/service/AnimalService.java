package com.somlits.livestockregistry.animal.service;

import com.somlits.livestockregistry.animal.dto.AnimalRequest;
import com.somlits.livestockregistry.animal.dto.AnimalResponse;
import com.somlits.livestockregistry.animal.entity.Animal;
import com.somlits.livestockregistry.animal.entity.AnimalStatus;
import com.somlits.livestockregistry.animal.entity.Species;
import com.somlits.livestockregistry.animal.repository.AnimalRepository;
import com.somlits.livestockregistry.exception.BusinessRuleViolationException;
import com.somlits.livestockregistry.exception.DuplicateResourceException;
import com.somlits.livestockregistry.exception.ResourceNotFoundException;
import com.somlits.livestockregistry.farmer.entity.Farmer;
import com.somlits.livestockregistry.farmer.entity.FarmerStatus;
import com.somlits.livestockregistry.farmer.repository.FarmerRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AnimalService {

    private static final Logger log =
            LoggerFactory.getLogger(AnimalService.class);

    private final AnimalRepository animalRepository;
    private final FarmerRepository farmerRepository;

    public AnimalService(AnimalRepository animalRepository, FarmerRepository farmerRepository) {
        this.animalRepository = animalRepository;
        this.farmerRepository = farmerRepository;
    }

    @Transactional
    public AnimalResponse createAnimal(AnimalRequest request) {
        log.info("Registering a new animal for farmer id: {}", request.getFarmerId());

        if (animalRepository.existsByTagNumber(request.getTagNumber())) {
            log.warn("Animal registration rejected: tag number {} is already registered",
                    request.getTagNumber());
            throw new DuplicateResourceException("Animal tag number already registered");
        }

        Farmer farmer = farmerRepository.findById(request.getFarmerId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Farmer not found with id: " + request.getFarmerId()));

        if (farmer.getStatus() != FarmerStatus.ACTIVE) {
            log.warn("Animal registration rejected: farmer id {} is not ACTIVE",
                    request.getFarmerId());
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

        Animal savedAnimal = animalRepository.save(animal);
        log.info("Animal registered successfully with id: {}", savedAnimal.getId());
        return new AnimalResponse(savedAnimal);
    }

    @Transactional
    public AnimalResponse updateAnimalStatus(Long id, AnimalStatus newStatus) {
        log.info("Updating status for animal id {} to {}", id, newStatus);

        Animal animal = animalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Animal not found with id: " + id));

        if (animal.getStatus() == AnimalStatus.DECEASED && newStatus == AnimalStatus.ALIVE) {
            log.warn("Animal status update rejected for id {}: DECEASED animal cannot become ALIVE", id);
            throw new BusinessRuleViolationException(
                    "A DECEASED animal cannot be changed back to ALIVE");
        }

        animal.setStatus(newStatus);
        Animal updatedAnimal = animalRepository.save(animal);
        log.info("Status updated successfully for animal id {}", id);
        return new AnimalResponse(updatedAnimal);
    }

    @Transactional
    public AnimalResponse transferAnimal(Long animalId, Long targetFarmerId) {
        log.info("Transferring animal id {} to farmer id {}", animalId, targetFarmerId);

        Animal animal = animalRepository.findById(animalId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Animal not found with id: " + animalId));

        if (animal.getStatus() == AnimalStatus.DECEASED) {
            log.warn("Animal transfer rejected for id {}: animal is DECEASED", animalId);
            throw new BusinessRuleViolationException(
                    "A DECEASED animal cannot be transferred");
        }

        Farmer targetFarmer = farmerRepository.findById(targetFarmerId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Farmer not found with id: " + targetFarmerId));

        if (targetFarmer.getStatus() != FarmerStatus.ACTIVE) {
            log.warn("Animal transfer rejected: target farmer id {} is not ACTIVE", targetFarmerId);
            throw new BusinessRuleViolationException(
                    "Animal can only be transferred to an ACTIVE farmer");
        }

        if (animal.getFarmer().getId().equals(targetFarmerId)) {
            log.warn("Animal transfer rejected for id {}: already belongs to farmer id {}",
                    animalId, targetFarmerId);
            throw new BusinessRuleViolationException(
                    "Animal is already registered to this farmer");
        }

        animal.setFarmer(targetFarmer);
        Animal transferredAnimal = animalRepository.save(animal);
        log.info("Animal id {} transferred successfully to farmer id {}", animalId, targetFarmerId);
        return new AnimalResponse(transferredAnimal);
    }

    @Transactional(readOnly = true)
    public AnimalResponse getAnimalById(Long id) {
        log.info("Retrieving animal with id: {}", id);
        Animal animal = animalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Animal not found with id: " + id));
        return new AnimalResponse(animal);
    }

    @Transactional(readOnly = true)
    public Page<AnimalResponse> getAnimals(
            Pageable pageable,
            Species species,
            AnimalStatus status,
            Long farmerId) {
        log.info("Retrieving animals with filters - species: {}, status: {}, farmer id: {}",
                species, status, farmerId);
        return animalRepository.findByFilters(species, status, farmerId, pageable)
                .map(AnimalResponse::new);
    }
}
