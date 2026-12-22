package com.somlits.livestockregistry.animal.dto;

import com.somlits.livestockregistry.animal.entity.AnimalStatus;
import jakarta.validation.constraints.NotNull;

public class AnimalStatusRequest {

    @NotNull(message = "Animal status is required")
    private AnimalStatus status;

    public AnimalStatusRequest() {
    }

    public AnimalStatus getStatus() {
        return status;
    }

    public void setStatus(AnimalStatus status) {
        this.status = status;
    }
}
