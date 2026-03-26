package com.pos_system.api.controllers.cart;

import com.pos_system.core.dtos.cart.CartItemRequest;
import com.pos_system.core.services.cart.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {
    private final CartService cartService;

    @GetMapping
    public Map<Object, Object> getCart(@RequestParam Long userId) {
        return cartService.getCart(userId);
    }

    @PostMapping("/add")
    public String add(@RequestBody CartItemRequest req){
        cartService.add(req.getUserId(), req.getProductId(), req.getQuantity());
        return "Added";
    }

    @PutMapping("/update")
    public String update(@RequestBody CartItemRequest req) {
        cartService.update(req.getUserId(), req.getProductId(), req.getQuantity());
        return "Updated";
    }

    @DeleteMapping("/remove/{productId}")
    public String remove(@RequestParam Long userId,
                         @PathVariable Long productId) {
        cartService.remove(userId, productId);
        return "Removed";
    }

    @DeleteMapping("/clear")
    public String clear(@RequestParam Long userId) {
        cartService.clear(userId);
        return "Cleared";
    }
}
