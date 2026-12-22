package com.somlits.livestockregistry.animal.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.somlits.livestockregistry.animal.dto.AnimalRequest;
import com.somlits.livestockregistry.animal.entity.Animal;
import com.somlits.livestockregistry.animal.entity.AnimalStatus;
import com.somlits.livestockregistry.animal.entity.Gender;
import com.somlits.livestockregistry.animal.entity.Species;
import com.somlits.livestockregistry.animal.service.AnimalService;
import com.somlits.livestockregistry.farmer.entity.Farmer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AnimalController.class)
class AnimalControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AnimalService animalService;

    @Test
    void createAnimal_returns201Created() throws Exception {
        // Arrange: prepare a valid request.
        AnimalRequest request = new AnimalRequest();
        request.setTagNumber("123456789012");
        request.setSpecies(Species.COW);
        request.setBreed("Jersey");
        request.setGender(Gender.FEMALE);
        request.setDateOfBirth(LocalDate.of(2023, 5, 10));
        request.setFarmerId(1L);

        // Prepare the animal returned by the mocked service.
        Farmer farmer = new Farmer();
        farmer.setId(1L);

        Animal savedAnimal = new Animal();
        savedAnimal.setId(1L);
        savedAnimal.setTagNumber("123456789012");
        savedAnimal.setSpecies(Species.COW);
        savedAnimal.setBreed("Jersey");
        savedAnimal.setGender(Gender.FEMALE);
        savedAnimal.setDateOfBirth(LocalDate.of(2023, 5, 10));
        savedAnimal.setStatus(AnimalStatus.ALIVE);
        savedAnimal.setFarmer(farmer);

        when(animalService.createAnimal(any(AnimalRequest.class)))
                .thenReturn(savedAnimal);

        // Act + Assert: send POST and verify the HTTP response.
        mockMvc.perform(post("/api/v1/animals")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tagNumber").value("123456789012"))
                .andExpect(jsonPath("$.species").value("COW"))
                .andExpect(jsonPath("$.farmerId").value(1));
    }

    @Test
    void createAnimal_withInvalidTagNumber_returns400BadRequest() throws Exception {
        // Arrange: all required fields are valid except the 12-digit tag number.
        AnimalRequest request = new AnimalRequest();
        request.setTagNumber("12345");
        request.setSpecies(Species.COW);
        request.setBreed("Jersey");
        request.setGender(Gender.FEMALE);
        request.setDateOfBirth(LocalDate.of(2023, 5, 10));
        request.setFarmerId(1L);

        // Act + Assert: validation should reject the request before calling the service.
        mockMvc.perform(post("/api/v1/animals")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verify(animalService, never()).createAnimal(any(AnimalRequest.class));
    }

    @Test
    void getAnimals_withNegativePage_returns400BadRequest() throws Exception {
        mockMvc.perform(get("/api/v1/animals").param("page", "-1"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getAnimals_withZeroSize_returns400BadRequest() throws Exception {
        mockMvc.perform(get("/api/v1/animals").param("size", "0"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getAnimals_withNegativeSize_returns400BadRequest() throws Exception {
        mockMvc.perform(get("/api/v1/animals").param("size", "-1"))
                .andExpect(status().isBadRequest());
    }
}
