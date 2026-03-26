package com.pos_system.infrastructure.repositories.promotion;

import com.pos_system.core.entities.Promotion;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IPromotionRepository extends JpaRepository<Promotion, Long> {
}
