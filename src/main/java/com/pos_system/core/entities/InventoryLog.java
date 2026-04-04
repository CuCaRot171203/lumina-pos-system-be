package com.pos_system.core.entities;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "inventory_logs")
@Getter @Setter
public class InventoryLog {
	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id")
    private Product product;

    @Column(name = "change_quantity")
    private Integer changeQuantity;

    private String type;

    @Column(name = "created_at")
    private java.time.LocalDateTime createdAt;
}
