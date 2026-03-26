package com.pos_system.api.controllers.promotion;

import com.pos_system.api.controllers.BaseController;
import com.pos_system.core.entities.Promotion;
import com.pos_system.core.services.promotion.PromotionService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/promotions")
public class PromotionController extends BaseController<Promotion, Long> {
    public PromotionController(PromotionService service) {
        super(service);
    }
}
