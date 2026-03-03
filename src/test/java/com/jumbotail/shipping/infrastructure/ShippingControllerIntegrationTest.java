package com.jumbotail.shipping.infrastructure;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jumbotail.shipping.infrastructure.adapter.in.dto.ShippingRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
class ShippingControllerIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    @Test
    void getNearestWarehouse_validSeller_returns200() throws Exception {
        mockMvc.perform(get("/api/v1/warehouse/nearest")
                        .param("sellerId", "1")
                        .param("productId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.warehouseId").exists())
                .andExpect(jsonPath("$.warehouseName").isNotEmpty());
    }

    @Test
    void getNearestWarehouse_unknownSeller_returns404() throws Exception {
        mockMvc.perform(get("/api/v1/warehouse/nearest")
                        .param("sellerId", "9999")
                        .param("productId", "1"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("SELLER_NOT_FOUND"));
    }

    @Test
    void getShippingCharge_validParams_returns200() throws Exception {
        mockMvc.perform(get("/api/v1/shipping-charge")
                        .param("warehouseId", "1")
                        .param("customerId", "1")
                        .param("deliverySpeed", "standard"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.shippingCharge").isNumber())
                .andExpect(jsonPath("$.transportMode").isNotEmpty())
                .andExpect(jsonPath("$.distanceKm").isNumber())
                .andExpect(jsonPath("$.estimatedDeliveryDays").isNumber());
    }

    @Test
    void getShippingCharge_invalidSpeed_returns422() throws Exception {
        mockMvc.perform(get("/api/v1/shipping-charge")
                        .param("warehouseId", "1")
                        .param("customerId", "1")
                        .param("deliverySpeed", "rocket"))
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    void calculateShipping_fullRequest_returns200() throws Exception {
        ShippingRequest request = new ShippingRequest();
        request.setSellerId(1L);
        request.setProductId(1L);
        request.setCustomerId(3L);
        request.setDeliverySpeed("express");

        mockMvc.perform(post("/api/v1/shipping-charge/calculate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.warehouseId").exists())
                .andExpect(jsonPath("$.shippingCharge").isNumber())
                .andExpect(jsonPath("$.deliverySpeed").value("express"));
    }

    @Test
    void calculateShipping_missingField_returns400() throws Exception {
        String badBody = """
                {"sellerId": 1, "productId": 1}
                """;

        mockMvc.perform(post("/api/v1/shipping-charge/calculate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(badBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"));
    }

    @Test
    void getRateCard_returns200WithAllModes() throws Exception {
        mockMvc.perform(get("/api/v1/shipping-charge/rate-card"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.transportModes", hasSize(3)))
                .andExpect(jsonPath("$.deliverySpeeds", hasSize(2)));
    }

    @Test
    void healthEndpoint_isUp() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    void correlationIdHeader_isReturnedInResponse() throws Exception {
        mockMvc.perform(get("/api/v1/shipping-charge/rate-card")
                        .header("X-Correlation-Id", "test-correlation-123"))
                .andExpect(status().isOk())
                .andExpect(header().string("X-Correlation-Id", "test-correlation-123"));
    }
}
