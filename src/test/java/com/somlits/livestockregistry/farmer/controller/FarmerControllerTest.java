package com.somlits.livestockregistry.farmer.controller;

import com.somlits.livestockregistry.farmer.service.FarmerService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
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
}
