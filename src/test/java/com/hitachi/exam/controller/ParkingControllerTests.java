package com.hitachi.exam.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ParkingControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void registersParkingLotAsJson() throws Exception {
        mockMvc.perform(post("/v1/api/parking-lots")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "lotId": "LOT-API-REGISTER",
                                  "location": "Bonifacio Global City",
                                  "capacity": 25
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.lotId").value("LOT-API-REGISTER"))
                .andExpect(jsonPath("$.location").value("Bonifacio Global City"))
                .andExpect(jsonPath("$.capacity").value(25))
                .andExpect(jsonPath("$.occupiedSpaces").value(0))
                .andExpect(jsonPath("$.availableSpaces").value(25));
    }

    @Test
    void checksVehicleInAndOutAsJson() throws Exception {
        registerParkingLot("LOT-API-FLOW", 1);
        registerVehicle("FLOW-123", "CAR", "Jane Doe");

        mockMvc.perform(post("/v1/api/parking-lots/LOT-API-FLOW/check-ins")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "licensePlate": "FLOW-123"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.lotId").value("LOT-API-FLOW"))
                .andExpect(jsonPath("$.licensePlate").value("FLOW-123"))
                .andExpect(jsonPath("$.checkedInAt").isString());

        mockMvc.perform(get("/v1/api/parking-lots/LOT-API-FLOW/occupancy"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.occupiedSpaces").value(1))
                .andExpect(jsonPath("$.availableSpaces").value(0));

        mockMvc.perform(get("/v1/api/parking-lots/LOT-API-FLOW/vehicles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].licensePlate").value("FLOW-123"))
                .andExpect(jsonPath("$[0].type").value("CAR"))
                .andExpect(jsonPath("$[0].ownerName").value("Jane Doe"));

        mockMvc.perform(post("/v1/api/parking-lots/LOT-API-FLOW/check-outs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "licensePlate": "FLOW-123"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lotId").value("LOT-API-FLOW"))
                .andExpect(jsonPath("$.licensePlate").value("FLOW-123"))
                .andExpect(jsonPath("$.checkedOutAt").isString());

        mockMvc.perform(get("/v1/api/parking-lots/LOT-API-FLOW/occupancy"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.occupiedSpaces").value(0))
                .andExpect(jsonPath("$.availableSpaces").value(1));
    }

    @Test
    void rejectsCheckInWhenLotIsFull() throws Exception {
        registerParkingLot("LOT-API-FULL", 1);
        registerVehicle("FULL-1", "CAR", "John Doe");
        registerVehicle("FULL-2", "TRUCK", "Jane Doe");

        checkIn("LOT-API-FULL", "FULL-1");

        mockMvc.perform(post("/v1/api/parking-lots/LOT-API-FULL/check-ins")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "licensePlate": "FULL-2"
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Parking lot is full: LOT-API-FULL"));
    }

    @Test
    void rejectsInvalidVehicleJson() throws Exception {
        mockMvc.perform(post("/v1/api/vehicles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "licensePlate": "BAD 123",
                                  "type": "CAR",
                                  "ownerName": "Jane Doe"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").isString());
    }

    private void registerParkingLot(String lotId, int capacity) throws Exception {
        mockMvc.perform(post("/v1/api/parking-lots")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "lotId": "%s",
                                  "location": "Makati",
                                  "capacity": %d
                                }
                                """.formatted(lotId, capacity)))
                .andExpect(status().isCreated());
    }

    private void registerVehicle(String licensePlate, String type, String ownerName) throws Exception {
        mockMvc.perform(post("/v1/api/vehicles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "licensePlate": "%s",
                                  "type": "%s",
                                  "ownerName": "%s"
                                }
                                """.formatted(licensePlate, type, ownerName)))
                .andExpect(status().isCreated());
    }

    private void checkIn(String lotId, String licensePlate) throws Exception {
        mockMvc.perform(post("/v1/api/parking-lots/{lotId}/check-ins", lotId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "licensePlate": "%s"
                                }
                                """.formatted(licensePlate)))
                .andExpect(status().isCreated());
    }
}
