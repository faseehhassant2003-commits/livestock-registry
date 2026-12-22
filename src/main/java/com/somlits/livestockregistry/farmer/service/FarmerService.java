package com.somlits.livestockregistry.farmer.service;

import com.somlits.livestockregistry.animal.entity.AnimalStatus;
import com.somlits.livestockregistry.animal.repository.AnimalRepository;
import com.somlits.livestockregistry.exception.BusinessRuleViolationException;
import com.somlits.livestockregistry.exception.DuplicateResourceException;
import com.somlits.livestockregistry.exception.ResourceNotFoundException;
import com.somlits.livestockregistry.farmer.dto.FarmerRequest;
import com.somlits.livestockregistry.farmer.entity.Farmer;
import com.somlits.livestockregistry.farmer.repository.FarmerRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FarmerService {

    private final FarmerRepository farmerRepository;
    private final AnimalRepository animalRepository;

    public FarmerService(FarmerRepository farmerRepository, AnimalRepository animalRepository) {
        this.farmerRepository = farmerRepository;
        this.animalRepository = animalRepository;
    }

    public Farmer createFarmer(FarmerRequest request) {
        if (farmerRepository.existsByMobileNumber(request.getMobile())) {
            throw new DuplicateResourceException("Mobile number already registered");
        }

        Farmer farmer = new Farmer();
        farmer.setName(request.getName());
        farmer.setMobileNumber(request.getMobile());
        farmer.setVillage(request.getVillage());

        return farmerRepository.save(farmer);
    }

    public List<Farmer> getAllFarmers() {
        return farmerRepository.findAll();
    }

    public Page<Farmer> getAllFarmers(Pageable pageable) {
        return farmerRepository.findAll(pageable);
    }

    public Page<Farmer> getFarmers(Pageable pageable, String status) {
        if (status == null || status.isBlank()) {
            return farmerRepository.findAll(pageable);
        }
        return farmerRepository.findByStatus(status, pageable);
    }

    public Farmer getFarmerById(Long id) {
        return farmerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Farmer not found with id: " + id));
    }

    public List<Farmer> getFarmersByStatus(String status) {
        return farmerRepository.findByStatus(status);
    }

    public Farmer updateFarmer(Long id, FarmerRequest request) {
        Farmer existingFarmer = farmerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Farmer not found with id: " + id));

        if (farmerRepository.existsByMobileNumberAndIdNot(request.getMobile(), id)) {
            throw new DuplicateResourceException("Mobile number already registered");
        }

        existingFarmer.setName(request.getName());
        existingFarmer.setMobileNumber(request.getMobile());
        existingFarmer.setVillage(request.getVillage());
        return farmerRepository.save(existingFarmer);
    }

    public Farmer updateFarmerStatus(Long id, String status) {
        Farmer farmer = getFarmerById(id);
        if ("INACTIVE".equalsIgnoreCase(status)
                && animalRepository.existsByFarmer_IdAndStatus(farmer.getId(), AnimalStatus.ALIVE)) {
            throw new BusinessRuleViolationException(
                    "Farmer cannot be deactivated while owning ALIVE animals");
        }
        farmer.setStatus(status);
        return farmerRepository.save(farmer);
    }

    public void deleteFarmer(Long id) {
        Farmer farmer = farmerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Farmer not found with id: " + id));
        farmerRepository.delete(farmer);
    }
}
