package com.pos_system.infrastructure.repositories.inventory;

import com.pos_system.core.entities.InventoryLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IInventoryLogRepository extends JpaRepository<InventoryLog, Long> {
}
