package com.somlits.livestockregistry.farmer.service;

import com.somlits.livestockregistry.exception.DuplicateResourceException;
import com.somlits.livestockregistry.exception.ResourceNotFoundException;
import com.somlits.livestockregistry.farmer.entity.Farmer;
import com.somlits.livestockregistry.farmer.repository.FarmerRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FarmerService {

    private final FarmerRepository farmerRepository;

    public FarmerService(FarmerRepository farmerRepository) {
        this.farmerRepository = farmerRepository;
    }

    public Farmer createFarmer(Farmer farmer) {
        if (farmerRepository.existsByMobileNumber(farmer.getMobileNumber())) {
            throw new DuplicateResourceException("Mobile number already registered");
        }
        return farmerRepository.save(farmer);
    }

    public List<Farmer> getAllFarmers() {
        return farmerRepository.findAll();
    }

    public Page<Farmer> getAllFarmers(Pageable pageable) {
        return farmerRepository.findAll(pageable);
    }

    public Farmer getFarmerById(Long id) {
        return farmerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Farmer not found with id: " + id));
    }

    public List<Farmer> getFarmersByStatus(String status) {
        return farmerRepository.findByStatus(status);
    }

    public Farmer updateFarmer(Long id, Farmer updatedFarmer) {
        Farmer existingFarmer = farmerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Farmer not found with id: " + id));

        if (farmerRepository.existsByMobileNumberAndIdNot(updatedFarmer.getMobileNumber(), id)) {
            throw new DuplicateResourceException("Mobile number already registered");
        }

        existingFarmer.setName(updatedFarmer.getName());
        existingFarmer.setMobileNumber(updatedFarmer.getMobileNumber());
        existingFarmer.setAddress(updatedFarmer.getAddress());
        return farmerRepository.save(existingFarmer);
    }

    public Farmer deactivateFarmer(Long id) {
        Farmer farmer = getFarmerById(id);
        farmer.setStatus("INACTIVE");
        return farmerRepository.save(farmer);
    }

    public Farmer activateFarmer(Long id) {
        Farmer farmer = getFarmerById(id);
        farmer.setStatus("ACTIVE");
        return farmerRepository.save(farmer);
    }

    public void deleteFarmer(Long id) {
        Farmer farmer = farmerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Farmer not found with id: " + id));
        farmerRepository.delete(farmer);
    }
}
