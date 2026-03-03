package com.jumbotail.shipping.infrastructure.adapter.in.rest;

import com.jumbotail.shipping.domain.port.in.ShippingUseCase;
import com.jumbotail.shipping.infrastructure.adapter.in.dto.FullShippingResponse;
import com.jumbotail.shipping.infrastructure.adapter.in.dto.ShippingChargeResponse;
import com.jumbotail.shipping.infrastructure.adapter.in.dto.ShippingRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/shipping-charge")
@RequiredArgsConstructor
@Validated
@Tag(name = "Shipping", description = "Shipping cost calculation APIs")
public class ShippingController {

    private final ShippingUseCase shippingUseCase;

    @GetMapping
    @Operation(
        summary = "Calculate shipping charge by warehouse + customer",
        description = "Given a warehouse ID, customer ID and delivery speed, returns the shipping charge and ETA."
    )
    public ResponseEntity<ShippingChargeResponse> getShippingCharge(
            @Parameter(description = "Warehouse ID", required = true)
            @RequestParam @NotNull Long warehouseId,
            @Parameter(description = "Customer ID", required = true)
            @RequestParam @NotNull Long customerId,
            @Parameter(description = "Delivery speed: standard or express", required = true)
            @RequestParam
            @Pattern(regexp = "standard|express", flags = Pattern.Flag.CASE_INSENSITIVE,
                     message = "deliverySpeed must be 'standard' or 'express'")
            String deliverySpeed) {

        return ResponseEntity.ok(
                shippingUseCase.calculateFromWarehouse(warehouseId, customerId, deliverySpeed));
    }

    @PostMapping("/calculate")
    @Operation(
        summary = "Full shipping calculation (seller → nearest warehouse → customer)",
        description = "Auto-selects the nearest warehouse for the seller, then calculates shipping to the customer."
    )
    public ResponseEntity<FullShippingResponse> calculateShipping(
            @Valid @RequestBody ShippingRequest request) {
        return ResponseEntity.ok(shippingUseCase.calculateFull(request));
    }

    @PostMapping("/bulk")
    @Operation(
        summary = "Bulk shipping estimates",
        description = "Process multiple shipping requests in a single call. Useful for cart-level estimation."
    )
    public ResponseEntity<List<FullShippingResponse>> bulkCalculate(
            @Valid @RequestBody List<@Valid ShippingRequest> requests) {
        return ResponseEntity.ok(shippingUseCase.calculateBulk(requests));
    }

    @GetMapping("/rate-card")
    @Operation(
        summary = "Get rate card",
        description = "Returns all transport modes with their thresholds and pricing formula."
    )
    public ResponseEntity<Map<String, Object>> getRateCard() {
        return ResponseEntity.ok(Map.of(
                "baseCharge", "Rs 10 (applied to all orders)",
                "transportModes", List.of(
                        Map.of("mode", "AEROPLANE", "threshold", "≥ 500 km", "rate", "Rs 1.00 / km / kg"),
                        Map.of("mode", "TRUCK",     "threshold", "100–499 km", "rate", "Rs 2.00 / km / kg"),
                        Map.of("mode", "MINI_VAN",  "threshold", "< 100 km",   "rate", "Rs 3.00 / km / kg")
                ),
                "deliverySpeeds", List.of(
                        Map.of("speed", "standard", "formula", "base + transport"),
                        Map.of("speed", "express",  "formula", "base + Rs 1.20/kg surcharge + transport")
                ),
                "etaLogic", Map.of(
                        "AEROPLANE", "1 day (express) / 3 days (standard)",
                        "TRUCK",     "1-2 days (express) / 3-4 days (standard)",
                        "MINI_VAN",  "1 day (express) / 3 days (standard)"
                )
        ));
    }
}
