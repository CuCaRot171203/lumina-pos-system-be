package com.pos_system.api.controllers.product;

import com.pos_system.core.dtos.product.ProductRequest;
import com.pos_system.core.dtos.product.ProductResponse;
import com.pos_system.core.services.products.ProductService;
import com.pos_system.core.services.storage.CloudinaryImageService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * Product controller
 * 
 * @author TungNT
 * @since 28/03/2026
 * @version 1.0
 */
@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;
    private final CloudinaryImageService cloudinaryImageService;

    /**
     * Phương thức lấy tất cả sản phẩm
     * 
     * @return List<ProductResponse>
     */
    @GetMapping
    public List<ProductResponse> getAll() {
        return productService.findAllWithCachePriority();
    }

    /**
     * Phương thức lấy sản phẩm theo id
     * 
     * @param id Product id
     * @return ProductResponse or null if not found
     */
    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> getById(@PathVariable Long id) {

        // Lấy sản phẩm theo id
        ProductResponse body = productService.findByIdAsResponse(id);

        // Kiểm tra sản phẩm có tồn tại không
        return body == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(body);
    }

    /**
     * Phương thức tạo sản phẩm
     * 
     * @param request ProductRequest
     * @return ProductResponse
     */
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ProductResponse> create(@Valid @RequestBody ProductRequest request) {
        // Tạo sản phẩm
        return ResponseEntity.ok(productService.create(request));
    }

    /**
     * Phương thức tạo sản phẩm kèm ảnh
     * 
     * @param request ProductRequest
     * @param image   MultipartFile
     * @return ProductResponse
     */
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ProductResponse> createWithImage(
            @RequestPart("product") @Valid ProductRequest request,
            @RequestPart(value = "image", required = false) MultipartFile image) {

        // Kiểm tra file ảnh có tồn tại không
        if (image != null && !image.isEmpty()) {
            // Upload ảnh sản phẩm
            request.setProductUrl(cloudinaryImageService.uploadProductImage(image));
        }
        return ResponseEntity.ok(productService.create(request));
    }

    /**
     * Phương thức cập nhật sản phẩm
     * 
     * @param id      Product id
     * @param request ProductRequest
     * @return ProductResponse or null if not found
     */
    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ProductResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody ProductRequest request) {

        // Cập nhật sản phẩm
        ProductResponse updated = productService.update(id, request);

        // Kiểm tra sản phẩm có tồn tại không
        return updated == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(updated);
    }

    /**
     * Phương thức cập nhật sản phẩm kèm ảnh
     * 
     * @param id      Product id
     * @param request ProductRequest
     * @param image   MultipartFile
     * @return ProductResponse or null if not found
     */
    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ProductResponse> updateWithImage(
            @PathVariable Long id,
            @RequestPart("product") @Valid ProductRequest request,
            @RequestPart(value = "image", required = false) MultipartFile image) {

        // Kiểm tra file ảnh có tồn tại không
        if (image != null && !image.isEmpty()) {
            // Upload ảnh sản phẩm
            request.setProductUrl(cloudinaryImageService.uploadProductImage(image));
        }

        // Cập nhật sản phẩm
        ProductResponse updated = productService.update(id, request);
        return updated == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(updated);
    }

    /**
     * Phương thức xóa sản phẩm
     * 
     * @param id Product id
     */
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        // Xóa sản phẩm
        productService.delete(id);
    }
}
