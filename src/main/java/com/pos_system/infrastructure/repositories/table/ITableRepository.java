package com.pos_system.infrastructure.repositories.table;

import com.pos_system.core.entities.TableEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ITableRepository extends JpaRepository<TableEntity, Long> {
}
