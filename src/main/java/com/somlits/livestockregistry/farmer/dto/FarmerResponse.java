package com.somlits.livestockregistry.farmer.dto;

import com.somlits.livestockregistry.farmer.entity.Farmer;
import com.somlits.livestockregistry.farmer.entity.FarmerStatus;

import java.time.LocalDateTime;

public class FarmerResponse {

    private Long id;
    private String name;
    private String mobileNumber;
    private String village;
    private FarmerStatus status;
    private LocalDateTime createdAt;

    public FarmerResponse(Farmer farmer) {
        this.id = farmer.getId();
        this.name = farmer.getName();
        this.mobileNumber = farmer.getMobileNumber();
        this.village = farmer.getVillage();
        this.status = farmer.getStatus();
        this.createdAt = farmer.getCreatedAt();
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getMobileNumber() {
        return mobileNumber;
    }

    public String getVillage() {
        return village;
    }

    public FarmerStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
