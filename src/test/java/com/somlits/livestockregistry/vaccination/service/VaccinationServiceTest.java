package com.somlits.livestockregistry.vaccination.service;

import com.somlits.livestockregistry.animal.entity.Animal;
import com.somlits.livestockregistry.animal.entity.AnimalStatus;
import com.somlits.livestockregistry.animal.repository.AnimalRepository;
import com.somlits.livestockregistry.exception.BusinessRuleViolationException;
import com.somlits.livestockregistry.vaccination.dto.VaccinationRequest;
import com.somlits.livestockregistry.vaccination.repository.VaccinationRepository;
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
class VaccinationServiceTest {

    @Mock
    private VaccinationRepository vaccinationRepository;

    @Mock
    private AnimalRepository animalRepository;

    @InjectMocks
    private VaccinationService vaccinationService;

    @Test
    void createVaccination_whenAnimalIsDeceased_throwsBusinessRuleViolationException() {
        // Arrange: prepare a deceased animal and a valid vaccination request.
        Long animalId = 1L;
        Animal deceasedAnimal = new Animal();
        deceasedAnimal.setStatus(AnimalStatus.DECEASED);

        VaccinationRequest request = new VaccinationRequest();
        request.setVaccineName("Rabies");
        request.setVaccinationDate(LocalDate.now());
        request.setAdministeredBy("Dr. Kumar");

        when(animalRepository.findById(animalId))
                .thenReturn(Optional.of(deceasedAnimal));

        // Act + Assert: vaccination of a deceased animal must be rejected.
        assertThrows(
                BusinessRuleViolationException.class,
                () -> vaccinationService.createVaccination(animalId, request)
        );

        // No vaccination record should be saved.
        verify(vaccinationRepository, never()).save(
                org.mockito.ArgumentMatchers.any()
        );
    }
}
