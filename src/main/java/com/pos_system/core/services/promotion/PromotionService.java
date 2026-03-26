package com.pos_system.core.services.promotion;

import com.pos_system.core.entities.Promotion;
import com.pos_system.core.services.BaseServiceImpl;
import com.pos_system.infrastructure.repositories.promotion.IPromotionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PromotionService extends BaseServiceImpl<Promotion, Long> {
    private final IPromotionRepository promotionRepository;

    @Override
    protected JpaRepository<Promotion, Long> getRepository() {
        return promotionRepository;
    }
}
