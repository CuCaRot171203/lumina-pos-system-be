package com.pos_system.core.services.inventory;

import com.pos_system.core.dtos.inventory.InventoryRequest;
import com.pos_system.core.entities.InventoryLog;
import com.pos_system.core.entities.Product;
import com.pos_system.infrastructure.repositories.inventory.IInventoryLogRepository;
import com.pos_system.infrastructure.repositories.product.IProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class InventoryService {
    private final IProductRepository productRepository;
    private final IInventoryLogRepository inventoryLogRepository;

    public void importStock(InventoryRequest request) {
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new RuntimeException("Product not found"));

        product.setQuantity(product.getQuantity() + request.getQuantity());
        productRepository.save(product);

        // LOG
        InventoryLog log = new InventoryLog();
        log.setProductId(product.getId());
        log.setChangeQuantity(request.getQuantity());
        log.setType("IMPORT");
        log.setCreatedAt(LocalDateTime.now());

        inventoryLogRepository.save(log);
    }

    // GET LOG METHOD
    public List<InventoryLog> getLogs() {
        return inventoryLogRepository.findAll();
    }
}
