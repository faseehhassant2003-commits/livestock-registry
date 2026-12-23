package com.somlits.livestockregistry.farmer.service;

import com.somlits.livestockregistry.animal.entity.AnimalStatus;
import com.somlits.livestockregistry.animal.repository.AnimalRepository;
import com.somlits.livestockregistry.exception.BusinessRuleViolationException;
import com.somlits.livestockregistry.exception.DuplicateResourceException;
import com.somlits.livestockregistry.exception.ResourceNotFoundException;
import com.somlits.livestockregistry.farmer.dto.FarmerRequest;
import com.somlits.livestockregistry.farmer.dto.FarmerResponse;
import com.somlits.livestockregistry.farmer.dto.FarmerSummaryResponse;
import com.somlits.livestockregistry.farmer.entity.Farmer;
import com.somlits.livestockregistry.farmer.entity.FarmerStatus;
import com.somlits.livestockregistry.farmer.repository.FarmerRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class FarmerService {

    private static final Logger log =
            LoggerFactory.getLogger(FarmerService.class);

    private final FarmerRepository farmerRepository;
    private final AnimalRepository animalRepository;

    public FarmerService(FarmerRepository farmerRepository, AnimalRepository animalRepository) {
        this.farmerRepository = farmerRepository;
        this.animalRepository = animalRepository;
    }

    @Transactional
    public FarmerResponse createFarmer(FarmerRequest request) {
        log.info("Registering a new farmer");

        if (farmerRepository.existsByMobileNumber(request.getMobile())) {
            log.warn("Farmer registration rejected: mobile number is already registered");
            throw new DuplicateResourceException("Mobile number already registered");
        }

        Farmer farmer = new Farmer();
        farmer.setName(request.getName());
        farmer.setMobileNumber(request.getMobile());
        farmer.setVillage(request.getVillage());

        Farmer savedFarmer = farmerRepository.save(farmer);
        log.info("Farmer registered successfully with id: {}", savedFarmer.getId());
        return new FarmerResponse(savedFarmer);
    }

    public List<FarmerResponse> getAllFarmers() {
        log.info("Retrieving all farmers");
        return farmerRepository.findAll().stream()
                .map(FarmerResponse::new)
                .toList();
    }

    public Page<FarmerResponse> getAllFarmers(Pageable pageable) {
        log.info("Retrieving farmers with pagination");
        return farmerRepository.findAll(pageable).map(FarmerResponse::new);
    }

    public Page<FarmerResponse> getFarmers(Pageable pageable, FarmerStatus status) {
        log.info("Retrieving farmers with status filter: {}", status);
        Page<Farmer> farmers = status == null
                ? farmerRepository.findAll(pageable)
                : farmerRepository.findByStatus(status, pageable);
        return farmers.map(FarmerResponse::new);
    }

    public FarmerResponse getFarmerById(Long id) {
        log.info("Retrieving farmer with id: {}", id);
        Farmer farmer = farmerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Farmer not found with id: " + id));
        return new FarmerResponse(farmer);
    }

    public FarmerSummaryResponse getFarmerSummary(Long id) {
        log.info("Retrieving animal summary for farmer id: {}", id);

        Farmer farmer = farmerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Farmer not found with id: " + id));

        long totalAnimals = animalRepository.countByFarmer_Id(id);
        long aliveAnimals = animalRepository.countByFarmer_IdAndStatus(id, AnimalStatus.ALIVE);
        long deceasedAnimals = animalRepository.countByFarmer_IdAndStatus(id, AnimalStatus.DECEASED);

        return new FarmerSummaryResponse(
                farmer.getId(),
                farmer.getName(),
                totalAnimals,
                aliveAnimals,
                deceasedAnimals
        );
    }

    public List<FarmerResponse> getFarmersByStatus(FarmerStatus status) {
        log.info("Retrieving farmers with status: {}", status);
        return farmerRepository.findByStatus(status).stream()
                .map(FarmerResponse::new)
                .toList();
    }

    @Transactional
    public FarmerResponse updateFarmer(Long id, FarmerRequest request) {
        log.info("Updating farmer with id: {}", id);

        Farmer existingFarmer = farmerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Farmer not found with id: " + id));

        if (farmerRepository.existsByMobileNumberAndIdNot(request.getMobile(), id)) {
            log.warn("Farmer update rejected for id {}: mobile number is already registered", id);
            throw new DuplicateResourceException("Mobile number already registered");
        }

        existingFarmer.setName(request.getName());
        existingFarmer.setMobileNumber(request.getMobile());
        existingFarmer.setVillage(request.getVillage());

        Farmer updatedFarmer = farmerRepository.save(existingFarmer);
        log.info("Farmer updated successfully with id: {}", id);
        return new FarmerResponse(updatedFarmer);
    }

    @Transactional
    public FarmerResponse updateFarmerStatus(Long id, FarmerStatus status) {
        log.info("Updating status for farmer id {} to {}", id, status);

        Farmer farmer = farmerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Farmer not found with id: " + id));
        if (FarmerStatus.INACTIVE == status
                && animalRepository.existsByFarmer_IdAndStatus(farmer.getId(), AnimalStatus.ALIVE)) {
            log.warn("Farmer deactivation rejected for id {}: farmer owns alive animals", id);
            throw new BusinessRuleViolationException(
                    "Farmer cannot be deactivated while owning ALIVE animals");
        }
        farmer.setStatus(status);

        Farmer updatedFarmer = farmerRepository.save(farmer);
        log.info("Status updated successfully for farmer id {}", id);
        return new FarmerResponse(updatedFarmer);
    }

    @Transactional
    public void deleteFarmer(Long id) {
        log.info("Deleting farmer with id: {}", id);

        Farmer farmer = farmerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Farmer not found with id: " + id));
        farmerRepository.delete(farmer);
        log.info("Farmer deleted successfully with id: {}", id);
    }
}
