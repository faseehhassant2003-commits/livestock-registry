package com.somlits.livestockregistry.vaccination.service;

import com.somlits.livestockregistry.animal.entity.Animal;
import com.somlits.livestockregistry.animal.entity.AnimalStatus;
import com.somlits.livestockregistry.animal.repository.AnimalRepository;
import com.somlits.livestockregistry.exception.BusinessRuleViolationException;
import com.somlits.livestockregistry.exception.ResourceNotFoundException;
import com.somlits.livestockregistry.vaccination.dto.VaccinationRequest;
import com.somlits.livestockregistry.vaccination.dto.VaccinationResponse;
import com.somlits.livestockregistry.vaccination.entity.Vaccination;
import com.somlits.livestockregistry.vaccination.repository.VaccinationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class VaccinationService {

    private static final Logger log =
            LoggerFactory.getLogger(VaccinationService.class);

    private final VaccinationRepository vaccinationRepository;
    private final AnimalRepository animalRepository;

    public VaccinationService(
            VaccinationRepository vaccinationRepository,
            AnimalRepository animalRepository) {
        this.vaccinationRepository = vaccinationRepository;
        this.animalRepository = animalRepository;
    }

    @Transactional
    public VaccinationResponse createVaccination(Long animalId, VaccinationRequest request) {
        log.info("Registering vaccination for animal id: {}", animalId);

        Animal animal = animalRepository.findById(animalId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Animal not found with id: " + animalId));

        if (animal.getStatus() == AnimalStatus.DECEASED) {
            log.warn("Vaccination rejected for animal id {}: animal is DECEASED", animalId);
            throw new BusinessRuleViolationException(
                    "A DECEASED animal cannot receive a vaccination");
        }

        if (request.getVaccinationDate().isBefore(animal.getDateOfBirth())) {
            log.warn("Vaccination rejected for animal id {}: vaccination date is before date of birth",
                    animalId);
            throw new BusinessRuleViolationException(
                    "Vaccination date cannot be before the animal's date of birth");
        }

        if (request.getNextDueDate() != null
                && !request.getNextDueDate().isAfter(request.getVaccinationDate())) {
            log.warn("Vaccination rejected for animal id {}: next due date is not after vaccination date",
                    animalId);
            throw new BusinessRuleViolationException(
                    "Next due date must be after the vaccination date");
        }

        LocalDate windowStart = request.getVaccinationDate().minusDays(30);
        boolean recentDuplicate = vaccinationRepository
                .existsByAnimalIdAndVaccineNameIgnoreCaseAndVaccinationDateBetween(
                        animalId,
                        request.getVaccineName(),
                        windowStart,
                        request.getVaccinationDate());

        if (recentDuplicate) {
            log.warn("Vaccination rejected for animal id {}: same vaccine was administered within 30 days",
                    animalId);
            throw new BusinessRuleViolationException(
                    "The same vaccine cannot be administered to the same animal within 30 days");
        }

        Vaccination vaccination = new Vaccination();
        vaccination.setVaccineName(request.getVaccineName());
        vaccination.setVaccinationDate(request.getVaccinationDate());
        vaccination.setNextDueDate(request.getNextDueDate());
        vaccination.setAdministeredBy(request.getAdministeredBy());
        vaccination.setAnimal(animal);

        Vaccination savedVaccination = vaccinationRepository.save(vaccination);
        log.info("Vaccination registered successfully with id {} for animal id {}",
                savedVaccination.getId(), animalId);
        return new VaccinationResponse(savedVaccination);
    }

    @Transactional(readOnly = true)
    public List<VaccinationResponse> getVaccinationsByAnimal(Long animalId) {
        log.info("Retrieving vaccination history for animal id: {}", animalId);

        if (!animalRepository.existsById(animalId)) {
            throw new ResourceNotFoundException("Animal not found with id: " + animalId);
        }

        return vaccinationRepository.findByAnimalIdOrderByVaccinationDateDesc(animalId)
                .stream()
                .map(VaccinationResponse::new)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<VaccinationResponse> getDueVaccinations(int withinDays) {
        LocalDate today = LocalDate.now();
        LocalDate end = today.plusDays(withinDays);
        log.info("Retrieving vaccinations due between {} and {}", today, end);

        return vaccinationRepository
                .findByNextDueDateBetweenAndAnimalStatusOrderByNextDueDateAsc(today, end, AnimalStatus.ALIVE)
                .stream()
                .map(VaccinationResponse::new)
                .toList();
    }
}

