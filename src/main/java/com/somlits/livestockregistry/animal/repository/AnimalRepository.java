package com.somlits.livestockregistry.animal.repository;

import com.somlits.livestockregistry.animal.entity.Animal;
import com.somlits.livestockregistry.animal.entity.AnimalStatus;
import com.somlits.livestockregistry.animal.entity.Species;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface AnimalRepository extends JpaRepository<Animal, Long> {

    boolean existsByTagNumber(String tagNumber);

    boolean existsByFarmer_IdAndStatus(Long farmerId, AnimalStatus status);

    long countByFarmer_Id(Long farmerId);

    long countByFarmer_IdAndStatus(Long farmerId, AnimalStatus status);

    @Query("""
            SELECT a.species, COUNT(a)
            FROM Animal a
            WHERE a.farmer.id = :farmerId
            GROUP BY a.species
            ORDER BY a.species
            """)
    List<Object[]> countAnimalsBySpeciesForFarmer(@Param("farmerId") Long farmerId);

    @Query("""
            SELECT a FROM Animal a
            WHERE (:species IS NULL OR a.species = :species)
              AND (:status IS NULL OR a.status = :status)
              AND (:farmerId IS NULL OR a.farmer.id = :farmerId)
            """)
    Page<Animal> findByFilters(
            @Param("species") Species species,
            @Param("status") AnimalStatus status,
            @Param("farmerId") Long farmerId,
            Pageable pageable);
}
