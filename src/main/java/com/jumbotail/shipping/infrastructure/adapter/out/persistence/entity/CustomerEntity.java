package com.jumbotail.shipping.infrastructure.adapter.out.persistence.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "customers")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CustomerEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String phone;
    private Double lat;
    private Double lng;
    private String gstNumber;
    private String pincode;
    private String tier;
    private Double creditLimit;
    private String preferredDeliverySlot;
    private Boolean isActive;

    @CreationTimestamp
    private LocalDateTime createdAt;
}
