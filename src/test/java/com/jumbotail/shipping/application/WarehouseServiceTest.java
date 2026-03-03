package com.jumbotail.shipping.application;

import com.jumbotail.shipping.domain.exception.SellerNotFoundException;
import com.jumbotail.shipping.domain.exception.WarehouseNotFoundException;
import com.jumbotail.shipping.domain.model.Seller;
import com.jumbotail.shipping.domain.model.Warehouse;
import com.jumbotail.shipping.domain.port.out.SellerRepository;
import com.jumbotail.shipping.domain.port.out.WarehouseRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WarehouseServiceTest {

    @Mock private WarehouseRepository warehouseRepository;
    @Mock private SellerRepository sellerRepository;

    @InjectMocks private WarehouseServiceImpl warehouseService;

    @Test
    void findNearestWarehouse_returnsClosestWarehouse() {
        Seller seller = Seller.builder().id(1L).lat(12.9716).lng(77.5946).isActive(true).build();

        Warehouse near    = Warehouse.builder().id(1L).name("Near WH").lat(13.0).lng(77.6).isActive(true).build();
        Warehouse far     = Warehouse.builder().id(2L).name("Far WH").lat(28.6).lng(77.2).isActive(true).build();
        Warehouse farther = Warehouse.builder().id(3L).name("Farther WH").lat(19.0).lng(72.8).isActive(true).build();

        when(sellerRepository.findById(1L)).thenReturn(Optional.of(seller));
        when(warehouseRepository.findAllActive()).thenReturn(List.of(near, far, farther));

        Warehouse result = warehouseService.findNearestWarehouse(1L, 1L);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getName()).isEqualTo("Near WH");
    }

    @Test
    void findNearestWarehouse_unknownSeller_throwsException() {
        when(sellerRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> warehouseService.findNearestWarehouse(99L, 1L))
                .isInstanceOf(SellerNotFoundException.class);
    }

    @Test
    void findNearestWarehouse_noActiveWarehouses_throwsException() {
        Seller seller = Seller.builder().id(1L).lat(12.9716).lng(77.5946).isActive(true).build();
        when(sellerRepository.findById(1L)).thenReturn(Optional.of(seller));
        when(warehouseRepository.findAllActive()).thenReturn(List.of());

        assertThatThrownBy(() -> warehouseService.findNearestWarehouse(1L, 1L))
                .isInstanceOf(WarehouseNotFoundException.class)
                .hasMessageContaining("No active warehouses");
    }
}
