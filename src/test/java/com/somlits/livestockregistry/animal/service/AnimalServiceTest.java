package com.somlits.livestockregistry.animal.service;

import com.somlits.livestockregistry.animal.dto.AnimalRequest;
import com.somlits.livestockregistry.animal.entity.Animal;
import com.somlits.livestockregistry.animal.entity.AnimalStatus;
import com.somlits.livestockregistry.animal.entity.Gender;
import com.somlits.livestockregistry.animal.entity.Species;
import com.somlits.livestockregistry.animal.repository.AnimalRepository;
import com.somlits.livestockregistry.exception.BusinessRuleViolationException;
import com.somlits.livestockregistry.farmer.entity.Farmer;
import com.somlits.livestockregistry.farmer.entity.FarmerStatus;
import com.somlits.livestockregistry.farmer.repository.FarmerRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AnimalServiceTest {

    @Mock
    private AnimalRepository animalRepository;

    @Mock
    private FarmerRepository farmerRepository;

    @InjectMocks
    private AnimalService animalService;

    @Test
    void transferAnimal_whenAnimalIsDeceased_throwsBusinessRuleViolationException() {
        Long animalId = 1L;
        Animal deceasedAnimal = new Animal();
        deceasedAnimal.setStatus(AnimalStatus.DECEASED);

        when(animalRepository.findById(animalId))
                .thenReturn(Optional.of(deceasedAnimal));

        assertThrows(
                BusinessRuleViolationException.class,
                () -> animalService.transferAnimal(animalId, 2L)
        );

        verify(farmerRepository, never()).findById(2L);
    }

    @Test
    void transferAnimal_whenTargetFarmerIsInactive_throwsBusinessRuleViolationException() {
        Long animalId = 1L;
        Long targetFarmerId = 2L;

        Animal animal = new Animal();
        animal.setStatus(AnimalStatus.ALIVE);

        Farmer inactiveFarmer = new Farmer();
        inactiveFarmer.setId(targetFarmerId);
        inactiveFarmer.setStatus(FarmerStatus.INACTIVE);

        when(animalRepository.findById(animalId))
                .thenReturn(Optional.of(animal));
        when(farmerRepository.findById(targetFarmerId))
                .thenReturn(Optional.of(inactiveFarmer));

        assertThrows(
                BusinessRuleViolationException.class,
                () -> animalService.transferAnimal(animalId, targetFarmerId)
        );

        verify(animalRepository, never()).save(animal);
    }

    @Test
    void transferAnimal_whenTargetFarmerIsCurrentOwner_throwsBusinessRuleViolationException() {
        Long animalId = 1L;
        Long currentFarmerId = 2L;

        Farmer currentFarmer = new Farmer();
        currentFarmer.setId(currentFarmerId);
        currentFarmer.setStatus(FarmerStatus.ACTIVE);

        Animal animal = new Animal();
        animal.setStatus(AnimalStatus.ALIVE);
        animal.setFarmer(currentFarmer);

        when(animalRepository.findById(animalId))
                .thenReturn(Optional.of(animal));
        when(farmerRepository.findById(currentFarmerId))
                .thenReturn(Optional.of(currentFarmer));

        assertThrows(
                BusinessRuleViolationException.class,
                () -> animalService.transferAnimal(animalId, currentFarmerId)
        );

        verify(animalRepository, never()).save(animal);
    }

    @Test
    void updateAnimalStatus_whenDeceasedAnimalIsChangedToAlive_throwsBusinessRuleViolationException() {
        Long animalId = 1L;
        Animal deceasedAnimal = new Animal();
        deceasedAnimal.setStatus(AnimalStatus.DECEASED);

        when(animalRepository.findById(animalId))
                .thenReturn(Optional.of(deceasedAnimal));

        assertThrows(
                BusinessRuleViolationException.class,
                () -> animalService.updateAnimalStatus(animalId, AnimalStatus.ALIVE)
        );

        verify(animalRepository, never()).save(deceasedAnimal);
    }

    @Test
    void createAnimal_whenFarmerIsInactive_throwsBusinessRuleViolationException() {
        // Arrange: prepare an inactive farmer and a valid animal request.
        Long farmerId = 1L;
        Farmer inactiveFarmer = new Farmer();
        inactiveFarmer.setId(farmerId);
        inactiveFarmer.setStatus(FarmerStatus.INACTIVE);

        AnimalRequest request = new AnimalRequest();
        request.setTagNumber("123456789012");
        request.setSpecies(Species.COW);
        request.setBreed("Jersey");
        request.setGender(Gender.FEMALE);
        request.setDateOfBirth(LocalDate.of(2023, 5, 10));
        request.setFarmerId(farmerId);

        when(farmerRepository.findById(farmerId))
                .thenReturn(Optional.of(inactiveFarmer));

        // Act + Assert: registration under an inactive farmer must be rejected.
        assertThrows(
                BusinessRuleViolationException.class,
                () -> animalService.createAnimal(request)
        );

        // The animal must not be saved.
        verify(animalRepository, never()).save(org.mockito.ArgumentMatchers.any(Animal.class));
    }

    @Test
    void createAnimal_whenFarmerIsActive_savesAnimal() {
        Long farmerId = 1L;
        Farmer activeFarmer = new Farmer();
        activeFarmer.setId(farmerId);
        activeFarmer.setStatus(FarmerStatus.ACTIVE);

        AnimalRequest request = new AnimalRequest();
        request.setTagNumber("123456789012");
        request.setSpecies(Species.COW);
        request.setBreed("Jersey");
        request.setGender(Gender.FEMALE);
        request.setDateOfBirth(LocalDate.of(2023, 5, 10));
        request.setFarmerId(farmerId);

        when(farmerRepository.findById(farmerId))
                .thenReturn(Optional.of(activeFarmer));
        when(animalRepository.save(org.mockito.ArgumentMatchers.any(Animal.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        animalService.createAnimal(request);

        verify(animalRepository).save(org.mockito.ArgumentMatchers.any(Animal.class));
    }

    @Test
    void transferAnimal_whenTargetFarmerIsActive_transfersAnimal() {
        Long animalId = 1L;
        Long currentFarmerId = 2L;
        Long targetFarmerId = 3L;

        Farmer currentFarmer = new Farmer();
        currentFarmer.setId(currentFarmerId);
        currentFarmer.setStatus(FarmerStatus.ACTIVE);

        Farmer targetFarmer = new Farmer();
        targetFarmer.setId(targetFarmerId);
        targetFarmer.setStatus(FarmerStatus.ACTIVE);

        Animal animal = new Animal();
        animal.setStatus(AnimalStatus.ALIVE);
        animal.setFarmer(currentFarmer);

        when(animalRepository.findById(animalId))
                .thenReturn(Optional.of(animal));
        when(farmerRepository.findById(targetFarmerId))
                .thenReturn(Optional.of(targetFarmer));
        when(animalRepository.save(animal)).thenReturn(animal);

        animalService.transferAnimal(animalId, targetFarmerId);

        verify(animalRepository).save(animal);
    }
}
