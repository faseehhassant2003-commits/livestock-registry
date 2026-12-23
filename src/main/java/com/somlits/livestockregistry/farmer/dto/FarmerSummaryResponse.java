package com.somlits.livestockregistry.farmer.dto;

import java.util.Map;

public class FarmerSummaryResponse {

    private Long farmerId;
    private long totalAnimals;
    private Map<String, Long> bySpecies;

    public FarmerSummaryResponse(Long farmerId, long totalAnimals, Map<String, Long> bySpecies) {
        this.farmerId = farmerId;
        this.totalAnimals = totalAnimals;
        this.bySpecies = bySpecies;
    }

    public Long getFarmerId() {
        return farmerId;
    }

    public long getTotalAnimals() {
        return totalAnimals;
    }

    public Map<String, Long> getBySpecies() {
        return bySpecies;
    }
}
