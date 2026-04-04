package com.pos_system.core.services.products;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pos_system.core.dtos.product.ProductRequest;
import com.pos_system.core.dtos.product.ProductResponse;
import com.pos_system.core.entities.Category;
import com.pos_system.core.entities.Product;
import com.pos_system.core.services.BaseServiceImpl;
import com.pos_system.infrastructure.repositories.category.ICategoryRepository;
import com.pos_system.infrastructure.repositories.product.IProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Product service
 * 
 * @author TungNT
 * @since 28/03/2026
 * @version 1.0
 */
@Service
@RequiredArgsConstructor
@SuppressWarnings("null")
public class ProductService extends BaseServiceImpl<Product, Long> {

    private static final String CACHE_ALL = "products:all";

    private final IProductRepository productRepository;
    private final ICategoryRepository categoryRepository;
    private final RedisTemplate<String, Object> redisTemplate;
    private final ObjectMapper objectMapper;

    /**
     * Create a new cache key by id
     * 
     * @param id Product id
     * @return Cache key
     * @return
     */
    private static String cacheKeyById(Long id) {
        return "products:id:" + id;
    }

    @Override
    protected JpaRepository<Product, Long> getRepository() {
        return productRepository;
    }

    /**
     * Phương thức tìm tất cả sản phẩm với ưu tiên Redis
     * 
     * @return List of ProductResponse
     */
    public List<ProductResponse> findAllWithCachePriority() {
        // Lấy dữ liệu từ Redis
        Object cached = redisTemplate.opsForValue().get(CACHE_ALL);

        // Kiểm tra dữ liệu từ Redis có hợp lệ không
        List<ProductResponse> fromCache = listFromCache(cached);

        // Nếu có dữ liệu từ Redis thì trả về
        if (fromCache != null) {
            return fromCache;
        }

        // Nếu không có dữ liệu từ Redis thì load từ DB
        List<ProductResponse> products = productRepository.findAllBy().stream()
                .map(this::toResponse)
                .toList();

        // Ghi lại cache
        redisTemplate.opsForValue().set(CACHE_ALL, products);
        return products;
    }

    /**
     * Phương thức tìm sản phẩm theo id với ưu tiên Redis
     * 
     * @param id Product id
     * @return ProductResponse or null if not found
     */
    public ProductResponse findByIdAsResponse(Long id) {

        // Lấy dữ liệu từ Redis
        Object cached = redisTemplate.opsForValue().get(cacheKeyById(id));

        // Kiểm tra dữ liệu từ Redis có hợp lệ không
        ProductResponse fromCache = singleFromCache(cached);

        // Nếu có dữ liệu từ Redis thì trả về
        if (fromCache != null) {
            return fromCache;
        }

        // Nếu không có dữ liệu từ Redis thì load từ DB
        Product product = productRepository.findOneById(id).orElse(null);
        if (product == null) {
            return null;
        }

        // Chuyển đổi thành ProductResponse
        ProductResponse response = toResponse(product);

        // Ghi lại cache
        redisTemplate.opsForValue().set(cacheKeyById(id), response);
        return response;
    }

    /**
     * Phương thức tạo sản phẩm
     * 
     * @param request ProductRequest
     * @return ProductResponse
     */
    public ProductResponse create(ProductRequest request) {

        // Xây dựng sản phẩm từ request
        Product product = buildProductFromRequest(request, new Product());

        // Lưu sản phẩm vào DB
        Product savedProduct = productRepository.save(product);

        // Xóa cache
        evictListCache();

        // Chuyển đổi thành ProductResponse
        return toResponse(savedProduct);
    }

    /**
     * Phương thức cập nhật sản phẩm
     * 
     * @param id      Product id
     * @param request ProductRequest
     * @return ProductResponse or null if not found
     */
    public ProductResponse update(Long id, ProductRequest request) {

        // Kiểm tra sản phẩm có tồn tại không
        Optional<Product> optionalProduct = productRepository.findOneById(id);

        // Nếu sản phẩm không tồn tại thì trả về null
        if (optionalProduct.isEmpty()) {
            return null;
        }

        // Xây dựng sản phẩm từ request
        Product product = buildProductFromRequest(request, optionalProduct.get());

        // Lưu sản phẩm vào DB
        Product savedProduct = productRepository.save(product);

        // Xóa cache
        evictProductCaches(id);

        // Chuyển đổi thành ProductResponse
        return toResponse(savedProduct);
    }

    /**
     * Phương thức xóa sản phẩm
     * 
     * @param id Product id
     */
    @Override
    public void delete(Long id) {
        // Xóa sản phẩm khỏi DB
        super.delete(id);

        // Xóa cache
        evictProductCaches(id);
    }

    /**
     * Xóa cache tất cả sản phẩm
     */
    private void evictListCache() {
        redisTemplate.delete(CACHE_ALL);
    }

    /**
     * Xóa cache sản phẩm theo id
     * 
     * @param id Product id
     */
    private void evictProductCaches(Long id) {

        // Xóa cache tất cả sản phẩm
        redisTemplate.delete(CACHE_ALL);

        // Xóa cache sản phẩm theo id
        redisTemplate.delete(cacheKeyById(id));
    }

    /**
     * Chuyển đổi dữ liệu từ Redis thành List<ProductResponse>
     * 
     * @param cached
     * @return List<ProductResponse> or null if not found
     */
    private List<ProductResponse> listFromCache(Object cached) {

        // Kiểm tra dữ liệu từ Redis có hợp lệ không
        if (cached == null) {
            return null;
        }

        // Kiểm tra dữ liệu từ Redis có phải là List<ProductResponse> không
        if (!(cached instanceof List<?> list)) {
            return null;
        }

        // Kiểm tra dữ liệu từ Redis có trống không
        if (list.isEmpty()) {
            return List.of();
        }

        // Kiểm tra dữ liệu từ Redis có phải là ProductResponse không
        Object first = list.get(0);

        // Kiểm tra dữ liệu từ Redis có phải là ProductResponse không
        if (first instanceof ProductResponse) {
            return list.stream().map(ProductResponse.class::cast).toList();
        }

        // Kiểm tra dữ liệu từ Redis có phải là Map không
        if (first instanceof Map) {
            return list.stream()
                    .map(o -> objectMapper.convertValue(o, ProductResponse.class))
                    .toList();
        }
        return null;
    }

    /**
     * Chuyển đổi dữ liệu từ Redis thành ProductResponse
     * 
     * @param cached
     * @return ProductResponse or null if not found
     */
    private ProductResponse singleFromCache(Object cached) {

        // Kiểm tra dữ liệu từ Redis có hợp lệ không
        if (cached == null) {
            return null;
        }

        // Kiểm tra dữ liệu từ Redis có phải là ProductResponse không
        if (cached instanceof ProductResponse response) {
            return response;
        }

        // Kiểm tra dữ liệu từ Redis có phải là Map không
        if (cached instanceof Map<?, ?>) {
            return objectMapper.convertValue(cached, ProductResponse.class);
        }
        return null;
    }

    /**
     * Phương thức xây dựng sản phẩm từ request
     * 
     * @param request ProductRequest
     * @param product Product
     * @return Product
     */
    private Product buildProductFromRequest(ProductRequest request, Product product) {

        // Xây dựng sản phẩm từ request
        product.setName(request.getName());
        product.setPrice(request.getPrice());
        product.setQuantity(request.getQuantity());
        product.setStatus(request.getStatus() == null ? 1 : request.getStatus());
        product.setProductUrl(request.getProductUrl());

        // Kiểm tra category id có tồn tại không
        if (request.getCategoryId() != null) {
            // Lấy category từ DB
            Category category = categoryRepository.findById(request.getCategoryId()).orElse(null);

            // Kiểm tra category có tồn tại không
            if (category == null) {
                return null;
            }

            // Set category cho sản phẩm
            product.setCategory(category);
        } else {
            // Set category cho sản phẩm
            product.setCategory(null);
        }

        return product;
    }

    /**
     * Phương thức chuyển đổi sản phẩm thành ProductResponse
     * 
     * @param product Product
     * @return ProductResponse
     */
    private ProductResponse toResponse(Product product) {

        // Lấy category từ sản phẩm
        Category category = product.getCategory();

        // Chuyển đổi thành ProductResponse
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getPrice(),
                product.getQuantity(),
                product.getStatus(),
                product.getProductUrl(),
                category != null ? category.getId() : null,
                category != null ? category.getName() : null);
    }
}
