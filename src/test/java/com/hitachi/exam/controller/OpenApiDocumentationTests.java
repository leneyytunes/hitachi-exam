package com.hitachi.exam.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class OpenApiDocumentationTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void openApiDocsIncludeSmartParkEndpoints() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("SmartPark Parking Management API"))
                .andExpect(jsonPath("$.paths['/v1/api/parking-lots'].post").exists())
                .andExpect(jsonPath("$.paths['/v1/api/vehicles'].post").exists())
                .andExpect(jsonPath("$.paths['/v1/api/parking-lots/{lotId}/check-ins'].post").exists())
                .andExpect(jsonPath("$.paths['/v1/api/parking-lots/{lotId}/check-outs'].post").exists())
                .andExpect(jsonPath("$.paths['/v1/api/parking-lots/{lotId}/occupancy'].get").exists())
                .andExpect(jsonPath("$.paths['/v1/api/parking-lots/{lotId}/vehicles'].get").exists());
    }
}
