package com.somlits.livestockregistry.farmer.controller;

import com.somlits.livestockregistry.farmer.service.FarmerService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(FarmerController.class)
class FarmerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private FarmerService farmerService;

    @Test
    void getFarmers_withNegativePage_returns400BadRequest() throws Exception {
        mockMvc.perform(get("/api/v1/farmers").param("page", "-1"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getFarmers_withZeroSize_returns400BadRequest() throws Exception {
        mockMvc.perform(get("/api/v1/farmers").param("size", "0"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getFarmers_withNegativeSize_returns400BadRequest() throws Exception {
        mockMvc.perform(get("/api/v1/farmers").param("size", "-1"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createFarmer_withMalformedJson_returnsStandard400Response() throws Exception {
        mockMvc.perform(post("/api/v1/farmers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"Rahul\", \"mobile\": }"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value(
                        "Malformed JSON request or invalid request value"))
                .andExpect(jsonPath("$.path").value("/api/v1/farmers"));
    }

    @Test
    void patchFarmersCollection_returnsStandard405Response() throws Exception {
        mockMvc.perform(patch("/api/v1/farmers"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.status").value(405))
                .andExpect(jsonPath("$.message").value(
                        "HTTP method not supported for this endpoint"))
                .andExpect(jsonPath("$.path").value("/api/v1/farmers"));
    }

    @Test
    void createFarmer_whenDatabaseConstraintIsViolated_returns409Conflict() throws Exception {
        when(farmerService.createFarmer(any()))
                .thenThrow(new DataIntegrityViolationException("Unique constraint violated"));

        mockMvc.perform(post("/api/v1/farmers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Race Test Farmer\","
                                + "\"mobile\":\"9876543211\","
                                + "\"village\":\"Kundoor\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"))
                .andExpect(jsonPath("$.path").value("/api/v1/farmers"));
    }
}
