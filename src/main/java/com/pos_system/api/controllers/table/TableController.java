package com.pos_system.api.controllers.table;

import com.pos_system.api.controllers.BaseController;
import com.pos_system.core.entities.TableEntity;
import com.pos_system.core.services.table.TableService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tables")
public class TableController extends BaseController<TableEntity, Long> {
    public TableController(TableService service) {
        super(service);
    }
}
