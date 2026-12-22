package com.somlits.livestockregistry.farmer.dto;

import com.somlits.livestockregistry.farmer.entity.FarmerStatus;
import jakarta.validation.constraints.NotNull;

public class FarmerStatusRequest {

    @NotNull(message = "Status is required")
    private FarmerStatus status;

    public FarmerStatus getStatus() {
        return status;
    }

    public void setStatus(FarmerStatus status) {
        this.status = status;
    }
}
