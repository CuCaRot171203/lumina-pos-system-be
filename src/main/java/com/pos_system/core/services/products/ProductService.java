package com.pos_system.core.services.products;

import com.pos_system.core.entities.Product;
import com.pos_system.core.services.BaseServiceImpl;
import com.pos_system.infrastructure.repositories.product.IProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService extends BaseServiceImpl<Product, Long> {
    private final IProductRepository productRepository;
    private final RedisTemplate<String, Object> redisTemplate;

    private final String CACHE_KEY = "products:all";

    @Override
    protected JpaRepository<Product, Long> getRepository() {
        return productRepository;
    }

    @Override
    public List<Product> findAll() {
        java.lang.Object obj = redisTemplate.opsForValue().get(CACHE_KEY);

        if(obj instanceof List<?>) {
            System.out.println("GET FROM REDIS");
            return (List<Product>) obj;
        }

        List<Product> products = super.findAll();

        redisTemplate.opsForValue().set(CACHE_KEY, products);

        System.out.println("GET FROM DB");

        return products;
    }

    @Override
    public Product create(Product entity) {
        Product p = super.create(entity);
        redisTemplate.delete(CACHE_KEY);
        return p;
    }

    @Override
    public void delete(Long id) {
        super.delete(id);
        redisTemplate.delete(CACHE_KEY);
    }
}
