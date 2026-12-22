package com.somlits.livestockregistry.animal.repository;

import com.somlits.livestockregistry.animal.entity.Animal;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AnimalRepository extends JpaRepository<Animal, Long> {

    boolean existsByTagNumber(String tagNumber);
}
