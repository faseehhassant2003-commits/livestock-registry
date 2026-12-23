package com.somlits.livestockregistry;

import com.somlits.livestockregistry.animal.entity.Animal;
import com.somlits.livestockregistry.animal.entity.Gender;
import com.somlits.livestockregistry.animal.entity.Species;
import com.somlits.livestockregistry.animal.repository.AnimalRepository;
import com.somlits.livestockregistry.farmer.entity.Farmer;
import com.somlits.livestockregistry.farmer.repository.FarmerRepository;
import com.somlits.livestockregistry.vaccination.entity.Vaccination;
import com.somlits.livestockregistry.vaccination.repository.VaccinationRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class DataInitializer implements CommandLineRunner {

    private final FarmerRepository farmerRepository;
    private final AnimalRepository animalRepository;
    private final VaccinationRepository vaccinationRepository;

    public DataInitializer(
            FarmerRepository farmerRepository,
            AnimalRepository animalRepository,
            VaccinationRepository vaccinationRepository) {
        this.farmerRepository = farmerRepository;
        this.animalRepository = animalRepository;
        this.vaccinationRepository = vaccinationRepository;
    }

    @Override
    public void run(String... args) {

        // Insert sample data only when the database has no farmers.
        if (farmerRepository.count() > 0) {
            return;
        }

        // 1. Create and save farmers first.
        Farmer farmer1 = new Farmer();
        farmer1.setName("Ravi Kumar");
        farmer1.setMobileNumber("9876543210");
        farmer1.setVillage("Perinthalmanna");
        farmer1 = farmerRepository.save(farmer1);

        Farmer farmer2 = new Farmer();
        farmer2.setName("Arun Das");
        farmer2.setMobileNumber("9123456780");
        farmer2.setVillage("Malappuram");
        farmer2 = farmerRepository.save(farmer2);

        // 2. Create and save animals after their farmers exist.
        Animal animal1 = createAnimal(
                "123456789012", Species.COW, Gender.FEMALE, farmer1);
        Animal animal2 = createAnimal(
                "123456789013", Species.GOAT, Gender.MALE, farmer1);
        Animal animal3 = createAnimal(
                "123456789014", Species.BUFFALO, Gender.FEMALE, farmer2);
        Animal animal4 = createAnimal(
                "123456789015", Species.SHEEP, Gender.MALE, farmer2);

        animal1 = animalRepository.save(animal1);
        animal2 = animalRepository.save(animal2);
        animal3 = animalRepository.save(animal3);
        animal4 = animalRepository.save(animal4);

        // 3. Seed overdue, due-today, and future vaccination records.
        createVaccination(animal1, "FMD Vaccine", LocalDate.now().minusDays(30));
        createVaccination(animal2, "PPR Vaccine", LocalDate.now());
        createVaccination(animal3, "HS Vaccine", LocalDate.now().plusDays(30));
        createVaccination(animal4, "FMD Vaccine", LocalDate.now().minusDays(7));
    }

    private Animal createAnimal(
            String tagNumber,
            Species species,
            Gender gender,
            Farmer farmer) {

        Animal animal = new Animal();
        animal.setTagNumber(tagNumber);
        animal.setSpecies(species);
        animal.setGender(gender);
        animal.setBreed("Local Breed");
        animal.setDateOfBirth(LocalDate.now().minusYears(2));
        animal.setFarmer(farmer);
        return animal;
    }

    private void createVaccination(
            Animal animal,
            String vaccineName,
            LocalDate nextDueDate) {

        Vaccination vaccination = new Vaccination();
        vaccination.setAnimal(animal);
        vaccination.setVaccineName(vaccineName);
        vaccination.setVaccinationDate(LocalDate.now().minusDays(60));
        vaccination.setNextDueDate(nextDueDate);
        vaccination.setAdministeredBy("Dr. Kumar");

        vaccinationRepository.save(vaccination);
    }
}
