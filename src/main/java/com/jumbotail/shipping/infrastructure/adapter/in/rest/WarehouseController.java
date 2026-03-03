package com.jumbotail.shipping.infrastructure.adapter.in.rest;

import com.jumbotail.shipping.domain.model.Warehouse;
import com.jumbotail.shipping.domain.port.in.WarehouseUseCase;
import com.jumbotail.shipping.infrastructure.adapter.in.dto.NearestWarehouseResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/warehouse")
@RequiredArgsConstructor
@Validated
@Tag(name = "Warehouse", description = "Warehouse lookup APIs")
public class WarehouseController {

    private final WarehouseUseCase warehouseUseCase;

    @GetMapping("/nearest")
    @Operation(
        summary = "Find nearest warehouse for a seller",
        description = "Returns the geographically closest active warehouse to the given seller, using the Haversine formula."
    )
    public ResponseEntity<NearestWarehouseResponse> getNearestWarehouse(
            @Parameter(description = "Seller ID", required = true)
            @RequestParam @NotNull Long sellerId,
            @Parameter(description = "Product ID", required = true)
            @RequestParam @NotNull Long productId) {

        Warehouse warehouse = warehouseUseCase.findNearestWarehouse(sellerId, productId);
        return ResponseEntity.ok(NearestWarehouseResponse.from(warehouse));
    }
}
