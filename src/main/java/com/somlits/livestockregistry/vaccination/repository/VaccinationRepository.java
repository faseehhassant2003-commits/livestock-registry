package com.somlits.livestockregistry.vaccination.repository;

import com.somlits.livestockregistry.vaccination.entity.Vaccination;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface VaccinationRepository extends JpaRepository<Vaccination, Long> {

    List<Vaccination> findByAnimalIdOrderByVaccinationDateDesc(Long animalId);

    boolean existsByAnimalIdAndVaccineNameIgnoreCaseAndVaccinationDateBetween(
            Long animalId,
            String vaccineName,
            LocalDate startDate,
            LocalDate endDate);

    List<Vaccination> findByNextDueDateLessThanEqualOrderByNextDueDateAsc(LocalDate date);
}
