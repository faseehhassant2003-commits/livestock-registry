package com.somlits.livestockregistry.farmer.service;

import com.somlits.livestockregistry.animal.entity.AnimalStatus;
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

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FarmerServiceTest {

    @Mock
    private FarmerRepository farmerRepository;

    @Mock
    private AnimalRepository animalRepository;

    @InjectMocks
    private FarmerService farmerService;

    @Test
    void updateFarmerStatus_whenFarmerOwnsAliveAnimal_throwsBusinessRuleViolationException() {
        Long farmerId = 1L;
        Farmer farmer = new Farmer();
        farmer.setId(farmerId);
        farmer.setStatus(FarmerStatus.ACTIVE);

        when(farmerRepository.findById(farmerId)).thenReturn(Optional.of(farmer));
        when(animalRepository.existsByFarmer_IdAndStatus(farmerId, AnimalStatus.ALIVE)).thenReturn(true);

        assertThrows(BusinessRuleViolationException.class,
                () -> farmerService.updateFarmerStatus(farmerId, FarmerStatus.INACTIVE));

        verify(farmerRepository, never()).save(farmer);
    }

    @Test
    void updateFarmerStatus_whenFarmerOwnsNoAliveAnimals_allowsDeactivation() {
        Long farmerId = 1L;
        Farmer farmer = new Farmer();
        farmer.setId(farmerId);
        farmer.setStatus(FarmerStatus.ACTIVE);

        when(farmerRepository.findById(farmerId)).thenReturn(Optional.of(farmer));
        when(animalRepository.existsByFarmer_IdAndStatus(farmerId, AnimalStatus.ALIVE)).thenReturn(false);
        when(farmerRepository.save(farmer)).thenReturn(farmer);

        farmerService.updateFarmerStatus(farmerId, FarmerStatus.INACTIVE);

        verify(farmerRepository).save(farmer);
    }
}
