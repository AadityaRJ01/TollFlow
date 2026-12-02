package com.tollflow.vehicle;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tollflow.vehicle.dto.VehicleRegistrationRequest;
import com.tollflow.vehicle.dto.WalletAmountRequest;
import com.tollflow.vehicle.entity.VehicleType;
import com.tollflow.vehicle.repository.VehicleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {"eureka.client.enabled=false"})
@AutoConfigureMockMvc
class VehicleControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private VehicleRepository vehicleRepository;

    @BeforeEach
    void setUp() {
        vehicleRepository.deleteAll();
    }

    @Test
    void registerAndQueryVehicles() throws Exception {
        var request = new VehicleRegistrationRequest("ka01ab1234", "Aarav Mehta", VehicleType.CAR);

        MvcResult createdResult = mockMvc.perform(post("/api/vehicles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.vehicleNumber", is("KA01AB1234")))
                .andExpect(jsonPath("$.ownerName", is("Aarav Mehta")))
                .andExpect(jsonPath("$.vehicleType", is("CAR")))
                .andExpect(jsonPath("$.walletBalance", is(0.0)))
                .andExpect(jsonPath("$.createdAt", notNullValue()))
                .andReturn();

        Long id = objectMapper.readTree(createdResult.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(get("/api/vehicles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].vehicleNumber", is("KA01AB1234")));

        mockMvc.perform(get("/api/vehicles/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(id.intValue())))
                .andExpect(jsonPath("$.vehicleNumber", is("KA01AB1234")));
    }

    @Test
    void rejectsDuplicateVehicleNumber() throws Exception {
        var request = new VehicleRegistrationRequest("MH12CD5678", "Priya Nair", VehicleType.EV);

        mockMvc.perform(post("/api/vehicles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/vehicles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status", is(409)));
    }

    @Test
    void rejectsInvalidRegistrationPayload() throws Exception {
        var request = new VehicleRegistrationRequest("", "", null);

        mockMvc.perform(post("/api/vehicles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.vehicleNumber", notNullValue()))
                .andExpect(jsonPath("$.validationErrors.ownerName", notNullValue()))
                .andExpect(jsonPath("$.validationErrors.vehicleType", notNullValue()));
    }

    @Test
    void rechargeAndDeductWalletEnforcesPositiveAmountsAndNonNegativeBalance() throws Exception {
        var registerRequest = new VehicleRegistrationRequest("DL05EF9999", "Rohan Kapoor", VehicleType.SUV);

        MvcResult result = mockMvc.perform(post("/api/vehicles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isCreated())
                .andReturn();

        Long id = objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(get("/api/vehicles/{id}/balance", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.walletBalance", is(0.0)));

        mockMvc.perform(post("/api/vehicles/{id}/recharge", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new WalletAmountRequest(500.0))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.walletBalance", is(500.0)));

        mockMvc.perform(post("/api/vehicles/{id}/deduct", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new WalletAmountRequest(125.50))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.walletBalance", is(374.5)));

        mockMvc.perform(post("/api/vehicles/{id}/deduct", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new WalletAmountRequest(400.0))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)));

        mockMvc.perform(post("/api/vehicles/{id}/recharge", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new WalletAmountRequest(-10.0))))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/vehicles/{id}/balance", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.walletBalance", is(374.5)));
    }

    @Test
    void returnsNotFoundForMissingVehicle() throws Exception {
        mockMvc.perform(get("/api/vehicles/{id}", 999L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)));
    }
}
