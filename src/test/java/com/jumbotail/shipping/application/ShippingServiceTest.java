package com.jumbotail.shipping.application;

import com.jumbotail.shipping.domain.exception.CustomerNotFoundException;
import com.jumbotail.shipping.domain.exception.InvalidDeliverySpeedException;
import com.jumbotail.shipping.domain.exception.WarehouseNotFoundException;
import com.jumbotail.shipping.domain.model.Customer;
import com.jumbotail.shipping.domain.model.Warehouse;
import com.jumbotail.shipping.domain.port.in.WarehouseUseCase;
import com.jumbotail.shipping.domain.port.out.CustomerRepository;
import com.jumbotail.shipping.domain.port.out.ProductRepository;
import com.jumbotail.shipping.domain.port.out.WarehouseRepository;
import com.jumbotail.shipping.infrastructure.adapter.in.dto.ShippingChargeResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ShippingServiceTest {

    @Mock private WarehouseRepository warehouseRepository;
    @Mock private CustomerRepository customerRepository;
    @Mock private ProductRepository productRepository;
    @Mock private WarehouseUseCase warehouseUseCase;

    @InjectMocks private ShippingServiceImpl shippingService;

    private Warehouse bangaloreWarehouse;
    private Customer delhiCustomer;

    @BeforeEach
    void setUp() {
        bangaloreWarehouse = Warehouse.builder()
                .id(1L).name("JT Bengaluru").lat(13.0358).lng(77.5970)
                .isActive(true).build();

        delhiCustomer = Customer.builder()
                .id(1L).name("Delhi Customer").lat(28.6139).lng(77.2090)
                .isActive(true).build();
    }

    @Test
    void standardShipping_BangaloreToDelhi_usesAeroplaneOverlay() {
        when(warehouseRepository.findById(1L)).thenReturn(Optional.of(bangaloreWarehouse));
        when(customerRepository.findById(1L)).thenReturn(Optional.of(delhiCustomer));

        ShippingChargeResponse response = shippingService.calculateFromWarehouse(1L, 1L, "standard");

        assertThat(response.getTransportMode()).isEqualTo("AEROPLANE");
        assertThat(response.getDistanceKm()).isGreaterThan(1700.0); // BLR-DEL ~1750km
        assertThat(response.getShippingCharge()).isPositive();
        assertThat(response.getDeliverySpeed()).isEqualTo("standard");
    }

    @Test
    void expressShipping_hasHigherChargeAndLowerEta() {
        when(warehouseRepository.findById(1L)).thenReturn(Optional.of(bangaloreWarehouse));
        when(customerRepository.findById(1L)).thenReturn(Optional.of(delhiCustomer));

        ShippingChargeResponse standard = shippingService.calculateFromWarehouse(1L, 1L, "standard");
        ShippingChargeResponse express  = shippingService.calculateFromWarehouse(1L, 1L, "express");

        assertThat(express.getShippingCharge()).isGreaterThan(standard.getShippingCharge());
        assertThat(express.getEstimatedDeliveryDays()).isLessThan(standard.getEstimatedDeliveryDays());
    }

    @Test
    void unknownWarehouse_throwsWarehouseNotFoundException() {
        when(warehouseRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> shippingService.calculateFromWarehouse(99L, 1L, "standard"))
                .isInstanceOf(WarehouseNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void unknownCustomer_throwsCustomerNotFoundException() {
        when(warehouseRepository.findById(1L)).thenReturn(Optional.of(bangaloreWarehouse));
        when(customerRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> shippingService.calculateFromWarehouse(1L, 99L, "standard"))
                .isInstanceOf(CustomerNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void invalidDeliverySpeed_throwsException() {
        when(warehouseRepository.findById(1L)).thenReturn(Optional.of(bangaloreWarehouse));
        when(customerRepository.findById(1L)).thenReturn(Optional.of(delhiCustomer));

        assertThatThrownBy(() -> shippingService.calculateFromWarehouse(1L, 1L, "rocket"))
                .isInstanceOf(InvalidDeliverySpeedException.class)
                .hasMessageContaining("rocket");
    }
}
