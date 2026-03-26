package com.pos_system.core.entities;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "promotions")
@Getter @Setter
public class Promotion {
	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Column(name = "discount_percent")
    private Double discountPercent;
}
