package com.somlits.livestockregistry.animal.dto;

import jakarta.validation.constraints.NotNull;

public class AnimalTransferRequest {

    @NotNull(message = "Target farmer ID is required")
    private Long targetFarmerId;

    public AnimalTransferRequest() {
    }

    public Long getTargetFarmerId() {
        return targetFarmerId;
    }

    public void setTargetFarmerId(Long targetFarmerId) {
        this.targetFarmerId = targetFarmerId;
    }
}
