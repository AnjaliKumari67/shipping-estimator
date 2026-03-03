package com.jumbotail.shipping.infrastructure.adapter.out.persistence.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "sellers")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SellerEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String phone;
    private Double lat;
    private Double lng;
    private String gstNumber;
    private Double sellerRating;
    private String pickupAvailabilityWindow;
    private Boolean isActive;
}
