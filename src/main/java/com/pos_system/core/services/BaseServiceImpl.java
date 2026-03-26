package com.pos_system.core.services;

import java.util.List;

import com.pos_system.infrastructure.repositories.BaseRepository;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * 
 */
public abstract class BaseServiceImpl<T, ID> implements BaseService<T, ID> {
	
	protected abstract JpaRepository<T, ID> getRepository();

	@Override
	public List<T> findAll() {
		return getRepository().findAll();
	}
	
	@Override
	public T findById(ID id) {
		return getRepository().findById(id).orElse(null);
	}
	
	@Override
	public T create(T entity) {
		return getRepository().save(entity);
	}

    @Override
    public T update(ID id, T entity) {
        return getRepository().save(entity);
    }
	
	@Override
	public void delete(ID id) {
		getRepository().deleteById(id);
	}
}
