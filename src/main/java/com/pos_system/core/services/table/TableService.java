package com.pos_system.core.services.table;

import com.pos_system.core.entities.TableEntity;
import com.pos_system.core.services.BaseServiceImpl;
import com.pos_system.infrastructure.repositories.table.ITableRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TableService extends BaseServiceImpl<TableEntity, Long> {
    private final ITableRepository tableRepository;

    @Override
    protected JpaRepository<TableEntity, Long> getRepository() {
        return tableRepository;
    }
}
