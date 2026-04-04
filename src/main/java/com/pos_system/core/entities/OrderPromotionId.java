package com.pos_system.core.entities;

import jakarta.persistence.Embeddable;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

@Embeddable
@Getter
@Setter
public class OrderPromotionId implements Serializable {
    private Long orderId;
    private Long promotionId;
}