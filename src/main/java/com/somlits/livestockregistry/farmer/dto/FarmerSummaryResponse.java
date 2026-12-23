package com.somlits.livestockregistry.farmer.dto;

public class FarmerSummaryResponse {

    private Long farmerId;
    private String farmerName;
    private long totalAnimals;
    private long aliveAnimals;
    private long deceasedAnimals;

    public FarmerSummaryResponse(Long farmerId, String farmerName,
                                 long totalAnimals, long aliveAnimals, long deceasedAnimals) {
        this.farmerId = farmerId;
        this.farmerName = farmerName;
        this.totalAnimals = totalAnimals;
        this.aliveAnimals = aliveAnimals;
        this.deceasedAnimals = deceasedAnimals;
    }

    public Long getFarmerId() {
        return farmerId;
    }

    public String getFarmerName() {
        return farmerName;
    }

    public long getTotalAnimals() {
        return totalAnimals;
    }

    public long getAliveAnimals() {
        return aliveAnimals;
    }

    public long getDeceasedAnimals() {
        return deceasedAnimals;
    }
}
