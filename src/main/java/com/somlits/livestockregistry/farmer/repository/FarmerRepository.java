package com.somlits.livestockregistry.farmer.repository;

import com.somlits.livestockregistry.farmer.entity.Farmer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FarmerRepository extends JpaRepository<Farmer, Long> {

    boolean existsByMobileNumber(String mobileNumber);

    boolean existsByMobileNumberAndIdNot(String mobileNumber, Long id);

    List<Farmer> findByStatus(String status);

    Page<Farmer> findByStatus(String status, Pageable pageable);
}
