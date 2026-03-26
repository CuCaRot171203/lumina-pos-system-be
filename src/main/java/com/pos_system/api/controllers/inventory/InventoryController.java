package com.pos_system.api.controllers.inventory;

import com.pos_system.core.dtos.inventory.InventoryRequest;
import com.pos_system.core.entities.InventoryLog;
import com.pos_system.core.services.inventory.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
public class InventoryController {
    private final InventoryService inventoryService;

    @PostMapping("/import")
    public String importStock(@RequestBody InventoryRequest request) {
        inventoryService.importStock(request);
        return "IMPORT SUCCESS";
    }

    @GetMapping("/logs")
    public List<InventoryLog> getLogs() {
        return inventoryService.getLogs();
    }
}
