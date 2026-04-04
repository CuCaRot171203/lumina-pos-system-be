package com.pos_system.core.services.dashboard;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pos_system.core.dtos.dashboard.OrderSummaryDTO;
import com.pos_system.core.dtos.dashboard.RevenueDTO;
import com.pos_system.core.dtos.dashboard.TopProductDTO;
import com.pos_system.infrastructure.repositories.payments.IOrderItemRepository;
import com.pos_system.infrastructure.repositories.payments.IOrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;
import java.util.Map;

/**
 * Dashboard service
 * 
 * @author TungNT
 * @since 28/03/2026
 * @version 1.0
 */
@Service
@RequiredArgsConstructor
public class DashboardService {

    /**
     * Cache keys
     */
    private static final String CACHE_REVENUE = "dashboard:revenue";
    private static final String CACHE_TOP_PRODUCTS = "dashboard:top-products";
    private static final String CACHE_ORDERS_SUMMARY = "dashboard:orders-summary";
    private static final Duration CACHE_TTL = Duration.ofMinutes(2);

    private final IOrderRepository orderRepository;
    private final IOrderItemRepository orderItemRepository;
    private final RedisTemplate<String, Object> redisTemplate;
    private final ObjectMapper objectMapper;

    /**
     * Phương thức lấy doanh thu
     * 
     * @return RevenueDTO
     */
    public RevenueDTO getRevenue() {
        // Lấy doanh thu từ cache
        Object cached = redisTemplate.opsForValue().get(CACHE_REVENUE);

        // Lấy doanh thu từ cache
        RevenueDTO fromCache = revenueFromCache(cached);

        // Kiểm tra nếu có dữ liệu từ cache
        if (fromCache != null) {
            return fromCache;
        }

        // Lấy doanh thu từ database
        Double revenue = orderRepository.getTotalRevenue();

        // Tạo dữ liệu cho response
        RevenueDTO dto = new RevenueDTO(revenue != null ? revenue : 0);

        // Lưu doanh thu vào cache
        redisTemplate.opsForValue().set(CACHE_REVENUE, dto, CACHE_TTL);

        // Trả về dữ liệu
        return dto;
    }

    /**
     * Phương thức lấy top products
     * 
     * @return List<TopProductDTO>
     */
    public List<TopProductDTO> getTopProducts() {
        // Lấy top products từ cache
        Object cached = redisTemplate.opsForValue().get(CACHE_TOP_PRODUCTS);

        // Lấy top products từ cache
        List<TopProductDTO> fromCache = topProductsFromCache(cached);

        // Kiểm tra nếu có dữ liệu từ cache
        if (fromCache != null) {
            return fromCache;
        }

        // Lấy top products từ database
        List<TopProductDTO> list = orderItemRepository.getTopProducts();

        // Lưu top products vào cache
        redisTemplate.opsForValue().set(CACHE_TOP_PRODUCTS, list, CACHE_TTL);
        return list;
    }

    /**
     * Phương thức lấy summary orders
     * 
     * @return OrderSummaryDTO
     */
    public OrderSummaryDTO getOrderSummary() {
        // Lấy summary orders từ cache
        Object cached = redisTemplate.opsForValue().get(CACHE_ORDERS_SUMMARY);

        // Lấy summary orders từ cache
        OrderSummaryDTO fromCache = orderSummaryFromCache(cached);

        // Kiểm tra nếu có dữ liệu từ cache
        if (fromCache != null) {
            return fromCache;
        }

        // Lấy total orders từ database
        Long total = orderRepository.countTotalOrders();

        // Lấy done orders từ database
        Long done = orderRepository.countDoneOrders();

        // Lấy cancelled orders từ database
        Long cancel = orderRepository.countCancelledOrders();

        // Tạo dữ liệu cho response
        OrderSummaryDTO dto = new OrderSummaryDTO(total, done, cancel);

        // Lưu summary orders vào cache
        redisTemplate.opsForValue().set(CACHE_ORDERS_SUMMARY, dto, CACHE_TTL);

        // Trả về dữ liệu
        return dto;
    }

    /**
     * Phương thức xóa cache dashboard
     * 
     * @return void
     */
    public void evictDashboardCaches() {
        // Xóa cache doanh thu
        redisTemplate.delete(CACHE_REVENUE);
        // Xóa cache top products
        redisTemplate.delete(CACHE_TOP_PRODUCTS);
        // Xóa cache summary orders
        redisTemplate.delete(CACHE_ORDERS_SUMMARY);
    }

    /**
     * Phương thức lấy doanh thu từ cache
     * 
     * @param cached Object
     * @return RevenueDTO
     */
    private RevenueDTO revenueFromCache(Object cached) {
        // Kiểm tra nếu cached là null
        if (cached == null) {
            return null;
        }
        // Kiểm tra nếu cached là RevenueDTO
        if (cached instanceof RevenueDTO dto) {
            return dto;
        }
        // Kiểm tra nếu cached là Map
        if (cached instanceof Map<?, ?>) {
            return objectMapper.convertValue(cached, RevenueDTO.class);
        }
        // Trả về null
        return null;
    }

    /**
     * Phương thức lấy summary orders từ cache
     * 
     * @param cached Object
     * @return OrderSummaryDTO
     */
    private OrderSummaryDTO orderSummaryFromCache(Object cached) {
        // Kiểm tra nếu cached là null
        if (cached == null) {
            return null;
        }
        // Kiểm tra nếu cached là OrderSummaryDTO
        if (cached instanceof OrderSummaryDTO dto) {
            return dto;
        }
        // Kiểm tra nếu cached là Map
        if (cached instanceof Map<?, ?>) {
            return objectMapper.convertValue(cached, OrderSummaryDTO.class);
        }
        // Trả về null
        return null;
    }

    /**
     * Phương thức lấy top products từ cache
     * 
     * @param cached Object
     * @return List<TopProductDTO>
     */
    private List<TopProductDTO> topProductsFromCache(Object cached) {
        // Kiểm tra nếu cached là null
        if (cached == null) {
            return null;
        }
        // Kiểm tra nếu cached là List
        if (!(cached instanceof List<?> list)) {
            return null;
        }
        // Kiểm tra nếu list là empty
        if (list.isEmpty()) {
            return List.of();
        }
        // Lấy phần tử đầu tiên của list
        Object first = list.get(0);
        if (first instanceof TopProductDTO) {
            return list.stream().map(TopProductDTO.class::cast).toList();
        }
        // Kiểm tra nếu first là Map
        if (first instanceof Map) {
            return list.stream()
                    .map(o -> objectMapper.convertValue(o, TopProductDTO.class))
                    .toList();
        }
        // Trả về null
        return null;
    }
}
