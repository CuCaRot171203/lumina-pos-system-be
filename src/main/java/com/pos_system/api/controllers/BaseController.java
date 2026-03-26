package com.pos_system.api.controllers;

import java.util.List;

import com.pos_system.core.services.BaseService;
import org.springframework.web.bind.annotation.*;

public abstract class BaseController<T, ID> {
	
	protected final BaseService<T, ID> service;

    protected BaseController(BaseService<T, ID> service){
        this.service = service;
    }

    /**
     * GET ALL - Lấy ra tất cả danh sách
     * @return list
     */
    @GetMapping
	public List<T> getAll() {
		return service.findAll();
	}

    /**
     *
     * @param id
     * @return
     */
    @GetMapping("/{id}")
	public T getById(@PathVariable ID id) {
		return service.findById(id);
	} 

    @PostMapping
	public T create(@RequestBody T t) {
		return service.create(t);
	}

    @PutMapping("/{id}")
    public T update(@PathVariable ID id, @RequestBody T t) {
        return service.update(id, t);
    }

    @DeleteMapping("/{id}")
	public void delete(@PathVariable ID id) {
		service.delete(id);
	}
}
